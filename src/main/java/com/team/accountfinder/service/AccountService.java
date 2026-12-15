package com.team.accountfinder.service;
import jakarta.annotation.PostConstruct;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.properties.ConfigurationProperties;
import com.team.accountfinder.repository.PostgresAccountRepository;


import com.team.accountfinder.model.Account;
import com.team.accountfinder.model.SearchCriteria;
import com.team.accountfinder.repository.ExcelAccountRepository;

@Service
@ConfigurationProperties(prefix = "app")
public class AccountService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(AccountService.class);

private final ExcelAccountRepository accountRepository;
private final ExcelFileService excelFileService;
private final PostgresAccountRepository postgresRepository;
private String accountSource = "excel";

private List<Account> accounts = new ArrayList<>();


    /*
     * The repository is created here because this matches
     * the current structure of the application.
     */
public AccountService(
        ObjectProvider<PostgresAccountRepository> postgresProvider) {

    this.accountRepository = new ExcelAccountRepository();
    this.excelFileService = new ExcelFileService();

    this.postgresRepository = postgresProvider.getIfAvailable();
}

public String getAccountSource() {
    return accountSource;
}

public void setAccountSource(String accountSource) {
    this.accountSource = accountSource == null
            ? "excel"
            : accountSource.trim().toLowerCase(Locale.ROOT);
}
    @PostConstruct
public void initializeAccounts() {

    if ("postgresql".equals(accountSource)) {

        LOGGER.info("Initializing accounts from PostgreSQL...");

        if (postgresRepository == null) {
            throw new IllegalStateException(
                    "PostgreSQL repository is not available."
            );
        }

        accounts = postgresRepository.findAllAccounts();

    } else if ("excel".equals(accountSource)) {

        LOGGER.info("Initializing accounts from Excel...");

        Path excelFile = excelFileService.getAccountFile();
        loadAccounts(excelFile);

    } else {

        throw new IllegalArgumentException(
                "Unsupported account source: " + accountSource
        );
    }

    LOGGER.info(
            "Account initialization completed from {}. {} account(s) loaded.",
            accountSource,
            accounts.size()
    );
}

    /*
     * Load accounts from the Excel workbook.
     */
    public void loadAccounts(Path excelFile) {

        accounts = accountRepository.loadAccounts(excelFile);

        LOGGER.info(
                "{} accounts loaded into AccountService",
                accounts.size()
        );
    }


    /*
     * Return a defensive copy of all loaded accounts.
     */
    public List<Account> getAllAccounts() {

        return new ArrayList<>(accounts);
    }


    /*
     * Update one account in the Excel file,
     * then reload the data.
     */
    public void updateAccount(
            Path excelFile,
            Account account) {
        if ("postgresql".equals(accountSource)) {
            throw new IllegalStateException(
                    "Excel updates are disabled in PostgreSQL mode."
            );
        }

        accountRepository.updateAccount(
                excelFile,
                account
        );

        loadAccounts(excelFile);
    }


    /*
     * Search method used by AccountApiController.
     */
    public List<Account> searchAccounts(
            SearchCriteria criteria) {

        if ("postgresql".equals(accountSource)) {
            if (postgresRepository == null) {
                throw new IllegalStateException(
                        "PostgreSQL repository is not available."
                );
            }
            return postgresRepository.searchAccounts(
                    criteria == null ? new SearchCriteria() : criteria
            );
        }

        if (criteria == null) {
            return getAllAccounts();
        }

        List<Account> resultsBeforeServiceMode = accounts.stream()
                .filter(account ->
                        matches(account, criteria)
                )
                .toList();

        LOGGER.info(
                "Service-mode filter input: serviceMode={}, records={}",
                criteria.getServiceMode(),
                resultsBeforeServiceMode.size()
        );

        List<Account> results = resultsBeforeServiceMode.stream()
                .filter(account ->
                        matchesServiceMode(
                                account,
                                criteria.getServiceMode()
                        )
                )
                .toList();

        LOGGER.info(
                "Service-mode filter output: serviceMode={}, records={}",
                criteria.getServiceMode(),
                results.size()
        );

        LOGGER.info(
                "Account search performed. {} result(s) found.",
                results.size()
        );

        return results;
    }


    /*
     * Optional compatibility method.
     *
     * This allows any older code that still calls
     * search(criteria) to continue working.
     */
    public List<Account> search(
            SearchCriteria criteria) {

        return searchAccounts(criteria);
    }


    /*
     * Check all search fields.
     */
    private boolean matches(
            Account account,
            SearchCriteria criteria) {

        return matchesExactOption(
                    account.getBrand(),
                    criteria.getBrand()
                )
                && matchesRequiredServices(
                    account,
                    criteria
                )

                && matchesText(
                    account.getAccountId(),
                    criteria.getAccountId()
                )

                && matchesText(
                    account.getUsername(),
                    criteria.getUsername()
                )

                && matchesText(
                    account.getResidentialAccountNumber(),
                    criteria.getResidentialAccountNumber()
                )

                && matchesExactOption(
                    account.getStatus(),
                    criteria.getStatus()
                )

                && matchesText(
                    account.getAccountCharacteristics(),
                    criteria.getAccountCharacteristics()
                )

                && matchesText(
                    account.getServices(),
                    criteria.getServices()
                )

                && matchesText(
                    account.getMobileNumber(),
                    criteria.getMobileNumber()
                )

                && matchesText(
                    account.getMobilityAccountNumber(),
                    criteria.getMobilityAccountNumber()
                )

                && matchesText(
                    account.getInternetB1(),
                    criteria.getInternetB1()
                )

                && matchesExactOption(
                    account.getInternetPlatform(),
                    criteria.getInternetPlatform()
                )

                && matchesText(
                    account.getInternetSpeed(),
                    criteria.getInternetSpeed()
                )

                && matchesExactOption(
                    account.getHasPods(),
                    criteria.getHasPods()
                )

                && matchesText(
                    account.getTvAccount(),
                    criteria.getTvAccount()
                )

                && matchesText(
                    account.getTvTechnology(),
                    criteria.getTvTechnology()
                )



                && matchesExactOption(
                        account.getCustomerType(),
                        criteria.getCustomerType()
                )
                

                && matchesText(
                    account.getLoopType(),
                    criteria.getLoopType()
                )

                && matchesText(
                    account.getEmail(),
                    criteria.getEmail()
                )

                && matchesProvince(
                    account.getProvince(),
                    criteria.getProvince()
                )

                

                && matchesGeneralKeyword(
                    account,
                    criteria.getGeneralKeyword()
                );
    }


    /*
     * Text inputs use partial, case-insensitive matching.
     *
     * Example:
     * Search value: "john"
     * Account value: "John.Smith"
     *
     * Result: match
     */
    private boolean matchesText(
            String accountValue,
            String searchValue) {

        if (isEmpty(searchValue)) {
            return true;
        }

        return normalize(accountValue)
                .contains(normalize(searchValue));
    }


    /*
     * Dropdown values use exact matching.
     *
     * An empty value or ALL means that the filter
     * should not be applied.
     */
    private boolean matchesExactOption(
            String accountValue,
            String selectedValue) {

        if (isEmpty(selectedValue)
                || "ALL".equalsIgnoreCase(
                        selectedValue.trim()
                )) {

            return true;
        }

        return normalize(accountValue)
                .equals(normalize(selectedValue));
    }


    /*
     * Required-service filters.
     *
     * Both Service Category and Services are checked
     * because Excel rows may store information in either field.
     */
private boolean matchesRequiredServices(
        Account account,
        SearchCriteria criteria) {

    String searchableServices = normalize(
            safe(account.getServiceCategory())
                    + " "
                    + safe(account.getServices())
    );

    boolean hasInternet =
            containsService(
                    searchableServices,
                    "internet",
                    "int"
            );

    boolean hasTv =
            containsService(
                    searchableServices,
                    "tv",
                    "television"
            );

    boolean hasMobility =
            containsService(
                    searchableServices,
                    "mobility",
                    "mobile",
                    "wireless",
                    "mdn"
            );

    boolean hasPhone =
            containsService(
                    searchableServices,
                    "phone",
                    "telephone",
                    "home phone",
                    "tel"
            );

    boolean hasSubscription =
            containsService(
                    searchableServices,
                    "subscription",
                    "subscriber",
                    "sub"
            );


    /*
     * Normal required-service matching.
     *
     * Every selected service must exist.
     */

    if (criteria.isInternetRequired()
            && !hasInternet) {

        return false;
    }

    if (criteria.isTvRequired()
            && !hasTv) {

        return false;
    }

    if (criteria.isMobilityRequired()
            && !hasMobility) {

        return false;
    }

    if (criteria.isPhoneRequired()
            && !hasPhone) {

        return false;
    }

    if (criteria.isSubscriptionRequired()
            && !hasSubscription) {

        return false;
    }


    return true;
}

boolean matchesServiceMode(
        Account account,
        String serviceModeValue) {

    String serviceMode = normalize(serviceModeValue);

    if ("mobility_only".equals(serviceMode)) {
        return hasService(
                        account,
                        "mdn",
                        "multi mdn",
                        "mobility",
                        "mobile"
                )
                && !hasService(account, "int", "internet")
                && !hasService(account, "tv", "television")
                && !hasService(
                        account,
                        "tel",
                        "phone",
                        "home phone"
                );
    }

    if ("internet_only".equals(serviceMode)) {
        return hasService(account, "int", "internet")
                && !hasService(
                        account,
                        "mdn",
                        "multi mdn",
                        "mobility",
                        "mobile"
                )
                && !hasService(account, "tv", "television")
                && !hasService(
                        account,
                        "tel",
                        "phone",
                        "home phone"
                );
    }

    return true;
}

private boolean hasService(
        Account account,
        String... serviceNames) {

    String searchableServices =
            safe(account.getServiceCategory())
                    + " "
                    + safe(account.getServices());

    return containsService(searchableServices, serviceNames);
}

private boolean containsService(
        String searchableServices,
        String... serviceNames) {

    if (isEmpty(searchableServices)) {
        return false;
    }

    String normalizedServices =
            normalizeServiceSeparators(
                    searchableServices
            );

    for (String serviceName : serviceNames) {

        String normalizedService =
                normalize(serviceName);

        if (normalizedService.contains(" ")) {

            if (normalizedServices.contains(
                    normalizedService
            )) {
                return true;
            }

            continue;
        }

        String[] tokens =
                normalizedServices.split("\\s+");

        for (String token : tokens) {

            if (token.equals(normalizedService)) {
                return true;
            }
        }
    }

    return false;
}

private String normalizeServiceSeparators(
        String value) {

    return normalize(value)
            .replace("/", " ")
            .replace(",", " ")
            .replace(";", " ")
            .replace("|", " ")
            .replace("+", " ")
            .replace("-", " ")
            .replaceAll("\\s+", " ")
            .trim();
}

    /*
     * Search multiple Account fields using one general keyword.
     */
    private boolean matchesGeneralKeyword(
            Account account,
            String keyword) {

        if (isEmpty(keyword)) {
            return true;
        }

        String search = normalize(keyword);

        return contains(
                    account.getAccountId(),
                    search
                )

                || contains(
                    account.getUsername(),
                    search
                )

                || contains(
                    account.getResidentialAccountNumber(),
                    search
                )

                || contains(
                    account.getMobilityAccountNumber(),
                    search
                )

                || contains(
                    account.getInternetB1(),
                    search
                )

                || contains(
                    account.getMobileNumber(),
                    search
                )

                || contains(
                    account.getPhoneNumber(),
                    search
                )

                || contains(
                    account.getEmail(),
                    search
                )

                || contains(
                    account.getAddress(),
                    search
                )

                || contains(
                    account.getServices(),
                    search
                )

                || contains(
                    account.getAccountCharacteristics(),
                    search
                );
    }


    /*
     * Province matching with normalization.
     *
     * Examples:
     * Québec = QUEBEC = QC
     * Ontario = ON
     * New Brunswick = NB
     */
    private boolean matchesProvince(
            String accountProvince,
            String selectedProvince) {

        if (isEmpty(selectedProvince)
                || "ALL".equalsIgnoreCase(
                        selectedProvince.trim()
                )) {

            return true;
        }

        return normalizeProvince(accountProvince)
                .equals(
                        normalizeProvince(selectedProvince)
                );
    }


    private String normalizeProvince(
            String value) {

        String province = normalize(value);

        return switch (province) {

            case "quebec", "qc" ->
                    "quebec";

            case "ontario", "on" ->
                    "ontario";

            case "manitoba", "mb" ->
                    "manitoba";

            case "british columbia",
                 "bc",
                 "colombie britannique",
                 "colombie-britannique" ->
                    "british columbia";

            case "new brunswick",
                 "nb",
                 "nouveau brunswick",
                 "nouveau-brunswick",
                 "moncton" ->
                    "new brunswick";

            case "saskatchewan",
                 "saskatoon",
                 "sk" ->
                    "saskatchewan";

            default ->
                    province;
        };
    }


    private boolean contains(
            String value,
            String normalizedSearch) {

        return normalize(value)
                .contains(normalizedSearch);
    }


    private boolean isEmpty(
            String value) {

        return value == null
                || value.trim().isEmpty();
    }


    private String safe(
            String value) {

        return value == null ? "" : value;
    }


    /*
     * Remove accents, extra spaces, and letter-case differences.
     *
     * Example:
     * Québec becomes quebec.
     */
    private String normalize(
            String value) {

        if (value == null) {
            return "";
        }

        String normalized =
                Normalizer.normalize(
                        value.trim(),
                        Normalizer.Form.NFD
                );

        normalized = normalized.replaceAll(
                "\\p{M}",
                ""
        );

        return normalized
                .toLowerCase(Locale.ROOT);
    }
    public Account updateAvailability(
            String accountId,
            String newAvailability) {

        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException(
                    "Account ID is required."
            );
        }

        if (newAvailability == null
                || newAvailability.isBlank()) {

            throw new IllegalArgumentException(
                    "Availability is required."
            );
        }

        String normalizedAvailability =
                newAvailability.trim().toUpperCase(Locale.ROOT);

        if (!normalizedAvailability.equals("AVAILABLE")
                && !normalizedAvailability.equals("RESERVED")) {

            throw new IllegalArgumentException(
                    "Availability must be AVAILABLE or RESERVED."
            );
        }

        if ("postgresql".equals(accountSource)) {
            if (postgresRepository == null) {
                throw new IllegalStateException(
                        "PostgreSQL repository is not available."
                );
            }
            Account updated = postgresRepository.updateAvailability(
                    accountId.trim(),
                    normalizedAvailability
            );
            accounts = accounts.stream()
                    .map(existing -> existing.getAccountId()
                            .equalsIgnoreCase(updated.getAccountId())
                                    ? updated
                                    : existing)
                    .toList();
            return updated;
        }

        Account account = accounts.stream()
                .filter(existingAccount ->
                        existingAccount.getAccountId() != null
                        && existingAccount
                                .getAccountId()
                                .equalsIgnoreCase(accountId)
                )
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Account not found: " + accountId
                        )
                );

        String currentAvailability = normalize(
                account.getAvailability()
        );

        /*
         * Only AVAILABLE accounts can be reserved.
         */
        if (normalizedAvailability.equals("RESERVED")
                && !currentAvailability.equals("available")) {

            throw new IllegalStateException(
                    "Only an AVAILABLE account can be reserved."
            );
        }

        /*
         * Only RESERVED accounts can be released.
         */
        if (normalizedAvailability.equals("AVAILABLE")
                && !currentAvailability.equals("reserved")) {

            throw new IllegalStateException(
                    "Only a RESERVED account can be released."
            );
        }

        account.setAvailability(normalizedAvailability);

        Path excelFile =
                excelFileService.getAccountFile();

        accountRepository.updateAccount(
                excelFile,
                account
        );

        /*
         * Reload Excel after the update.
         */
        loadAccounts(excelFile);

        return accounts.stream()
                .filter(updatedAccount ->
                        updatedAccount.getAccountId() != null
                        && updatedAccount
                                .getAccountId()
                                .equalsIgnoreCase(accountId)
                )
                .findFirst()
                .orElse(account);
    }
}