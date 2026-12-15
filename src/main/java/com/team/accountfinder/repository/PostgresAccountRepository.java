package com.team.accountfinder.repository;

import java.sql.Timestamp;
import java.text.Normalizer;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import com.team.accountfinder.model.Account;
import com.team.accountfinder.model.SearchCriteria;

@Repository
@Profile("postgres")
public class PostgresAccountRepository {

    private final JdbcTemplate jdbcTemplate;

    public PostgresAccountRepository(
            JdbcTemplate jdbcTemplate) {

        this.jdbcTemplate = jdbcTemplate;
    }

    public int countAccounts() {

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM public.accounts",
                Integer.class
        );

        return count == null ? 0 : count;
    }

    public List<Account> searchAccounts(SearchCriteria criteria) {
        StringBuilder sql = new StringBuilder("""
                SELECT account_id, username, residential_account_number,
                    status, account_details, services, service_category,
                    mobile_number, mobility_account_number, internet_b1,
                    internet_platform, modem, internet_speed, has_pods,
                    tv_account, tv_technology, customer_type, tv_equipment,
                    phone_number, loop_type, email, province, address,
                    postal_code, availability, reserved_by, reserved_date,
                    expected_release_date, brand
                FROM public.accounts
                """);
        List<Object> parameters = new ArrayList<>();
        List<String> conditions = new ArrayList<>();

        addContains(conditions, parameters, "account_id", criteria.getAccountId());
        addContains(conditions, parameters, "username", criteria.getUsername());
        addContains(conditions, parameters, "residential_account_number",
                criteria.getResidentialAccountNumber());
        addExact(conditions, parameters, "status", criteria.getStatus());
        addContains(conditions, parameters, "account_details",
                criteria.getAccountCharacteristics());
        addContains(conditions, parameters, "services", criteria.getServices());
        addContains(conditions, parameters, "mobile_number", criteria.getMobileNumber());
        addContains(conditions, parameters, "mobility_account_number",
                criteria.getMobilityAccountNumber());
        addContains(conditions, parameters, "internet_b1", criteria.getInternetB1());
        addExact(conditions, parameters, "internet_platform",
                criteria.getInternetPlatform());
        addContains(conditions, parameters, "internet_speed",
                criteria.getInternetSpeed());
        addExact(conditions, parameters, "has_pods", criteria.getHasPods());
        addContains(conditions, parameters, "tv_account", criteria.getTvAccount());
        addContains(conditions, parameters, "tv_technology",
                criteria.getTvTechnology());
        addExact(conditions, parameters, "customer_type",
                criteria.getCustomerType());
        addContains(conditions, parameters, "loop_type", criteria.getLoopType());
        addContains(conditions, parameters, "email", criteria.getEmail());
        addProvince(conditions, parameters, criteria.getProvince());
        addExact(conditions, parameters, "availability",
                criteria.getAvailability());
        addExact(conditions, parameters, "brand", criteria.getBrand());

        String serviceFields = serviceFieldsExpression();
        addRequiredService(conditions, parameters, serviceFields,
                criteria.isInternetRequired(), "internet|int");
        addRequiredService(conditions, parameters, serviceFields,
                criteria.isTvRequired(), "tv|television");
        addRequiredService(conditions, parameters, serviceFields,
                criteria.isMobilityRequired(), "mobility|mobile|wireless|mdn");
        addRequiredService(conditions, parameters, serviceFields,
                criteria.isPhoneRequired(), "phone|telephone|home phone|tel");
        addRequiredService(conditions, parameters, serviceFields,
                criteria.isSubscriptionRequired(),
                "subscription|subscriber|sub");
        addServiceMode(conditions, parameters, serviceFields,
                criteria.getServiceMode());
        addGeneralKeyword(conditions, parameters,
                criteria.getGeneralKeyword());

        if (!conditions.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", conditions));
        }
        sql.append(" ORDER BY id");

        return jdbcTemplate.query(sql.toString(), this::mapAccount,
                parameters.toArray());
    }

    public Account updateAvailability(String accountId, String newAvailability) {
        String expectedAvailability = "RESERVED".equals(newAvailability)
                ? "AVAILABLE"
                : "RESERVED";
        int updatedRows = jdbcTemplate.update("""
                UPDATE public.accounts
                SET availability = ?,
                    reserved_date = CASE
                        WHEN ? = 'RESERVED' THEN CURRENT_TIMESTAMP
                        ELSE NULL
                    END
                WHERE LOWER(TRIM(account_id)) = LOWER(TRIM(?))
                  AND UPPER(TRIM(COALESCE(availability, ''))) = ?
                """,
                newAvailability, newAvailability, accountId,
                expectedAvailability);

        Account account = findAccountById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + accountId);
        }
        if (updatedRows == 0) {
            throw new IllegalStateException(
                    "The account availability changed. Refresh and try again.");
        }
        return account;
    }

    private Account findAccountById(String accountId) {
        List<Account> matches = jdbcTemplate.query("""
                SELECT account_id, username, residential_account_number,
                    status, account_details, services, service_category,
                    mobile_number, mobility_account_number, internet_b1,
                    internet_platform, modem, internet_speed, has_pods,
                    tv_account, tv_technology, customer_type, tv_equipment,
                    phone_number, loop_type, email, province, address,
                    postal_code, availability, reserved_by, reserved_date,
                    expected_release_date, brand
                FROM public.accounts
                WHERE LOWER(TRIM(account_id)) = LOWER(TRIM(?))
                """, this::mapAccount, accountId);
        return matches.isEmpty() ? null : matches.get(0);
    }

    private Account mapAccount(java.sql.ResultSet rs, int rowNum)
            throws java.sql.SQLException {
        Account account = new Account();
        account.setAccountId(rs.getString("account_id"));
        account.setUsername(rs.getString("username"));
        account.setResidentialAccountNumber(
                rs.getString("residential_account_number"));
        account.setStatus(rs.getString("status"));
        account.setAccountCharacteristics(rs.getString("account_details"));
        account.setServices(rs.getString("services"));
        account.setServiceCategory(rs.getString("service_category"));
        account.setMobileNumber(rs.getString("mobile_number"));
        account.setMobilityAccountNumber(
                rs.getString("mobility_account_number"));
        account.setInternetB1(rs.getString("internet_b1"));
        account.setInternetPlatform(rs.getString("internet_platform"));
        account.setModem(rs.getString("modem"));
        account.setInternetSpeed(rs.getString("internet_speed"));
        account.setHasPods(rs.getString("has_pods"));
        account.setTvAccount(rs.getString("tv_account"));
        account.setTvTechnology(rs.getString("tv_technology"));
        account.setCustomerType(rs.getString("customer_type"));
        account.setTvEquipment(rs.getString("tv_equipment"));
        account.setPhoneNumber(rs.getString("phone_number"));
        account.setLoopType(rs.getString("loop_type"));
        account.setEmail(rs.getString("email"));
        account.setProvince(rs.getString("province"));
        account.setAddress(rs.getString("address"));
        account.setPostalCode(rs.getString("postal_code"));
        account.setAvailability(rs.getString("availability"));
        account.setReservedBy(rs.getString("reserved_by"));
        account.setBrand(rs.getString("brand"));

        Timestamp reservedDate = rs.getTimestamp("reserved_date");
        if (reservedDate != null) {
            account.setReservedDate(reservedDate.toLocalDateTime());
        }
        Timestamp expectedRelease = rs.getTimestamp("expected_release_date");
        if (expectedRelease != null) {
            account.setExpectedReleaseDate(
                    expectedRelease.toLocalDateTime().toLocalDate());
        }
        return account;
    }

    private void addContains(List<String> conditions, List<Object> parameters,
            String column, String value) {
        if (!isActive(value)) {
            return;
        }
        conditions.add("POSITION(? IN " + normalizedColumn(column) + ") > 0");
        parameters.add(normalize(value));
    }

    private void addExact(List<String> conditions, List<Object> parameters,
            String column, String value) {
        if (!isActive(value)) {
            return;
        }
        conditions.add(normalizedColumn(column) + " = ?");
        parameters.add(normalize(value));
    }

    private void addProvince(List<String> conditions, List<Object> parameters,
            String value) {
        if (!isActive(value) || "all".equalsIgnoreCase(value.trim())) {
            return;
        }
        String normalized = normalize(value);
        String[] provinces = switch (normalized) {
            case "quebec", "qc" -> new String[] {"quebec", "qc"};
            case "ontario", "on" -> new String[] {"ontario", "on"};
            case "manitoba", "mb" -> new String[] {"manitoba", "mb"};
            case "british columbia", "bc", "colombie britannique",
                    "colombie-britannique" ->
                    new String[] {"british columbia", "bc",
                            "colombie britannique", "colombie-britannique"};
            case "new brunswick", "nb", "nouveau brunswick",
                    "nouveau-brunswick", "moncton" ->
                    new String[] {"new brunswick", "nb", "nouveau brunswick",
                            "nouveau-brunswick", "moncton"};
            case "saskatchewan", "saskatoon", "sk" ->
                    new String[] {"saskatchewan", "saskatoon", "sk"};
            default -> new String[] {normalized};
        };
        conditions.add(normalizedColumn("province") + " IN ("
                + String.join(", ", java.util.Collections.nCopies(
                        provinces.length, "?")) + ")");
        for (String province : provinces) {
            parameters.add(normalize(province));
        }
    }

    private void addRequiredService(List<String> conditions,
            List<Object> parameters, String expression, boolean required,
            String alternatives) {
        if (required) {
            conditions.add(expression + " ~ ?");
            parameters.add("(^|[^a-z0-9])(" + alternatives + ")([^a-z0-9]|$)");
        }
    }

    private void addServiceMode(List<String> conditions, List<Object> parameters,
            String expression, String serviceMode) {
        String mode = normalize(serviceMode);
        if ("mobility_only".equals(mode)) {
            addRequiredService(conditions, parameters, expression, true,
                    "mdn|mobility|mobile");
            conditions.add("NOT (" + expression + " ~ ? OR " + expression
                    + " ~ ? OR " + expression + " ~ ?)");
            parameters.add("(^|[^a-z0-9])(int|internet)([^a-z0-9]|$)");
            parameters.add("(^|[^a-z0-9])(tv|television)([^a-z0-9]|$)");
            parameters.add("(^|[^a-z0-9])(tel|phone|home phone)([^a-z0-9]|$)");
        } else if ("internet_only".equals(mode)) {
            addRequiredService(conditions, parameters, expression, true,
                    "int|internet");
            conditions.add("NOT (" + expression + " ~ ? OR " + expression
                    + " ~ ? OR " + expression + " ~ ?)");
            parameters.add("(^|[^a-z0-9])(mdn|mobility|mobile)([^a-z0-9]|$)");
            parameters.add("(^|[^a-z0-9])(tv|television)([^a-z0-9]|$)");
            parameters.add("(^|[^a-z0-9])(tel|phone|home phone)([^a-z0-9]|$)");
        }
    }

    private void addGeneralKeyword(List<String> conditions,
            List<Object> parameters, String keyword) {
        if (!isActive(keyword)) {
            return;
        }
        String[] columns = {"account_id", "username",
                "residential_account_number", "mobility_account_number",
                "internet_b1", "mobile_number", "phone_number", "email",
                "address", "services", "account_details"};
        List<String> matches = new ArrayList<>();
        for (String column : columns) {
            matches.add("POSITION(? IN " + normalizedColumn(column) + ") > 0");
            parameters.add(normalize(keyword));
        }
        conditions.add("(" + String.join(" OR ", matches) + ")");
    }

    private String serviceFieldsExpression() {
        return "translate(lower(regexp_replace(coalesce(service_category, '')"
                + " || ' ' || coalesce(services, ''), '[-/,;|+]+', ' ', 'g')),"
                + " 'àáâäãåçèéêëìíîïñòóôöõùúûüýÿ',"
                + " 'aaaaaaceeeeiiiinooooouuuuyy')";
    }

    private String normalizedColumn(String column) {
        return "translate(lower(btrim(coalesce(" + column + ", ''))),"
                + " 'àáâäãåçèéêëìíîïñòóôöõùúûüýÿ',"
                + " 'aaaaaaceeeeiiiinooooouuuuyy')";
    }

    private boolean isActive(String value) {
        return value != null && !value.isBlank()
                && !"ALL".equalsIgnoreCase(value.trim());
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
    /* =====================================================
   READ ALL ACCOUNTS FROM POSTGRESQL
   ===================================================== */

public List<Account> findAllAccounts() {

    String sql = """
        SELECT
            account_id,
            username,
            residential_account_number,
            status,
            account_details,
            services,
            service_category,
            mobile_number,
            mobility_account_number,
            internet_b1,
            internet_platform,
            modem,
            internet_speed,
            has_pods,
            tv_account,
            tv_technology,
            customer_type,
            tv_equipment,
            phone_number,
            loop_type,
            email,
            province,
            address,
            postal_code,
            availability,
            reserved_by,
            reserved_date,
            expected_release_date,
            brand
        FROM public.accounts
        ORDER BY id
        """;

    return jdbcTemplate.query(sql, (rs, rowNum) -> {

        Account account = new Account();

        account.setAccountId(
                rs.getString("account_id"));

        account.setUsername(
                rs.getString("username"));

        account.setResidentialAccountNumber(
                rs.getString("residential_account_number"));

        account.setStatus(
                rs.getString("status"));

        account.setAccountCharacteristics(
                rs.getString("account_details"));

        account.setServices(
                rs.getString("services"));

        account.setServiceCategory(
                rs.getString("service_category"));

        account.setMobileNumber(
                rs.getString("mobile_number"));

        account.setMobilityAccountNumber(
                rs.getString("mobility_account_number"));

        account.setInternetB1(
                rs.getString("internet_b1"));

        account.setInternetPlatform(
                rs.getString("internet_platform"));

        account.setModem(
                rs.getString("modem"));

        account.setInternetSpeed(
                rs.getString("internet_speed"));

        account.setHasPods(
                rs.getString("has_pods"));

        account.setTvAccount(
                rs.getString("tv_account"));

        account.setTvTechnology(
                rs.getString("tv_technology"));

        account.setCustomerType(
                rs.getString("customer_type"));

        account.setTvEquipment(
                rs.getString("tv_equipment"));

        account.setPhoneNumber(
                rs.getString("phone_number"));

        account.setLoopType(
                rs.getString("loop_type"));

        account.setEmail(
                rs.getString("email"));

        account.setProvince(
                rs.getString("province"));

        account.setAddress(
                rs.getString("address"));

        account.setPostalCode(
                rs.getString("postal_code"));

        account.setAvailability(
                rs.getString("availability"));

        account.setReservedBy(
                rs.getString("reserved_by"));

        account.setBrand(
                rs.getString("brand"));


        /* Reservation date */

        Timestamp reservedDate =
                rs.getTimestamp("reserved_date");

        if (reservedDate != null) {

            account.setReservedDate(
                    reservedDate.toLocalDateTime());
        }


        /* Expected release date */

        Timestamp expectedRelease =
                rs.getTimestamp("expected_release_date");

        if (expectedRelease != null) {

            account.setExpectedReleaseDate(
                    expectedRelease
                            .toLocalDateTime()
                            .toLocalDate());
        }

        return account;
    });
}
}
