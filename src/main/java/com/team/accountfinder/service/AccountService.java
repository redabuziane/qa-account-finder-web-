package com.team.accountfinder.service;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.text.Normalizer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.team.accountfinder.model.Account;
import com.team.accountfinder.model.SearchCriteria;
import com.team.accountfinder.repository.ExcelAccountRepository;

public class AccountService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(AccountService.class);

    private final ExcelAccountRepository accountRepository;
    

    private List<Account> accounts = new ArrayList<>();

    public AccountService() {
        this.accountRepository = new ExcelAccountRepository();
    }

    public void loadAccounts(Path excelFile) {

        accounts = accountRepository.loadAccounts(excelFile);

        LOGGER.info(
                "{} accounts loaded into AccountService",
                accounts.size()
        );
    }

    public List<Account> getAllAccounts() {
        return new ArrayList<>(accounts);
    }
    
    
    
    
    
    public void updateAccount(
            Path excelFile,
            Account account) {

        ExcelAccountRepository repository =
                new ExcelAccountRepository();

        repository.updateAccount(
                excelFile,
                account
        );

        // Reload latest data after saving
        loadAccounts(excelFile);
    }
    
    
    
    
    
    
    public List<Account> search(SearchCriteria criteria) {

        if (criteria == null) {
            return getAllAccounts();
        }

        List<Account> results = accounts.stream()
                .filter(account ->
                        matches(account, criteria))
                .toList();

        LOGGER.info(
                "Account search performed. {} result(s) found.",
                results.size()
        );

        return results;
    }

    private boolean matches(
            Account account,
            SearchCriteria criteria) {

        return matchesRequiredServices(account, criteria)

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

                && matchesProvince(
                        account.getProvince(),
                        criteria.getProvince()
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

                && matchesText(
                    account.getTvPlatform(),
                    criteria.getTvPlatform()
                )

                && matchesText(
                    account.getPhoneNumber(),
                    criteria.getPhoneNumber()
                )

                && matchesText(
                    account.getLoopType(),
                    criteria.getLoopType()
                )

                && matchesText(
                    account.getEmail(),
                    criteria.getEmail()
                )

                && matchesExactOption(
                    account.getProvince(),
                    criteria.getProvince()
                )

                && matchesExactOption(
                    account.getAvailability(),
                    criteria.getAvailability()
                )

                && matchesGeneralKeyword(
                    account,
                    criteria.getGeneralKeyword()
                );
    }

    /*
     * Text fields use partial matching.
     *
     * Example:
     * Search = "internet"
     *
     * Matches:
     * "Internet"
     * "Mobility / Internet"
     * "Mobility / Internet / Television"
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
     * ComboBox fields use exact matching.
     *
     * Blank or ALL means:
     * do not apply this filter.
     */
    private boolean matchesExactOption(
            String accountValue,
            String searchValue) {

        if (isEmpty(searchValue)
                || "ALL".equalsIgnoreCase(
                        searchValue.trim())) {

            return true;
        }

        return normalize(accountValue)
                .equals(normalize(searchValue));
    }

    private boolean matchesGeneralKeyword(
            Account account,
            String keyword) {

        if (isEmpty(keyword)) {
            return true;
        }

        String search = normalize(keyword);

        return contains(account.getAccountId(), search)
                || contains(account.getUsername(), search)
                || contains(
                        account.getResidentialAccountNumber(),
                        search
                )
                || contains(
                        account.getMobilityAccountNumber(),
                        search
                )
                || contains(account.getInternetB1(), search)
                || contains(account.getMobileNumber(), search)
                || contains(account.getPhoneNumber(), search)
                || contains(account.getEmail(), search)
                || contains(account.getAddress(), search)
                || contains(account.getServices(), search)
                || contains(
                        account.getAccountCharacteristics(),
                        search
                );
    }

    private boolean contains(
            String value,
            String normalizedSearch) {

        return normalize(value)
                .contains(normalizedSearch);
    }

    private boolean isEmpty(String value) {

        return value == null
                || value.trim().isEmpty();
    }

    private String normalize(String value) {

        if (value == null) {
            return "";
        }

        String normalized = Normalizer.normalize(
                value.trim(),
                Normalizer.Form.NFD
        );

        normalized = normalized.replaceAll(
                "\\p{M}",
                ""
        );

        return normalized.toLowerCase(
                Locale.ROOT
        );
    }
    private boolean matchesRequiredServices(
            Account account,
            SearchCriteria criteria) {

        String category = normalize(
                account.getServiceCategory()
        );

        if (criteria.isInternetRequired()
                && !category.contains("internet")) {

            return false;
        }

        if (criteria.isTvRequired()
                && !category.contains("tv")) {

            return false;
        }

        if (criteria.isMobilityRequired()
                && !category.contains("mobility")) {

            return false;
        }

        if (criteria.isPhoneRequired()
                && !category.contains("phone")) {

            return false;
        }

        if (criteria.isSubscriptionRequired()
                && !category.contains("subscription")) {

            return false;
        }

        return true;
    }
    private String normalizeProvince(String value) {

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
                 "nouveau-brunswick" ->
                    "new brunswick";

            case "saskatchewan",
                 "saskatoon",
                 "sk" ->
                    "saskatchewan";

            default ->
                    province;
        };
    }
    private boolean matchesProvince(
            String accountProvince,
            String selectedProvince) {

        if (selectedProvince == null
                || selectedProvince.isBlank()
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
}