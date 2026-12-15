package com.team.accountfinder.repository;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.team.accountfinder.model.Account;

@Repository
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
