package com.team.accountfinder.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import com.team.accountfinder.model.Account;
import com.team.accountfinder.model.SearchCriteria;
import com.team.accountfinder.repository.PostgresAccountRepository;

class AccountServiceServiceModeTests {

    private final AccountService accountService =
            new AccountService(new StaticListableBeanFactory()
                    .getBeanProvider(PostgresAccountRepository.class));

    @Test
    void includesMdn() {
        assertMobilityOnlyMatches("MDN", true);
    }

    @Test
    void includesMultiMdn() {
        assertMobilityOnlyMatches("MULTI MDN", true);
    }

    @Test
    void includesMobilityAliases() {
        assertMobilityOnlyMatches("MOBILITY", true);
        assertMobilityOnlyMatches("MOBILE", true);
    }

    @Test
    void includesSubscriptionAlongsideMdn() {
        assertMobilityOnlyMatches("MDN / SUB", true);
    }

    @Test
    void includesSubscriptionLongFormAlongsideMultiMdn() {
        assertMobilityOnlyMatches("MULTI MDN / SUBSCRIPTION", true);
    }

    @Test
    void excludesMdnWithInternet() {
        assertMobilityOnlyMatches("MDN / INT", false);
    }

    @Test
    void excludesMdnWithInternetLongForm() {
        assertMobilityOnlyMatches("MDN / INTERNET", false);
    }

    @Test
    void excludesInternetAndPhoneEvenWhenSubscriptionIsPresent() {
        assertMobilityOnlyMatches(
                "MULTI MDN / INT / SUB / TEL",
                false
        );
    }

    @Test
    void excludesInternetAndTv() {
        assertMobilityOnlyMatches("MULTI MDN / INT / TV", false);
    }

    @Test
    void excludesTvAndInternetWithoutMobility() {
        assertMobilityOnlyMatches("INT / TV", false);
    }

    @Test
    void excludesNullServices() {
        assertMobilityOnlyMatches(null, false);
    }

    @Test
    void excludesEmptyServices() {
        assertMobilityOnlyMatches("", false);
    }

    @Test
    void matchesServiceValuesCaseInsensitivelyAcrossCommaSeparatedValues() {
        assertMobilityOnlyMatches("  multi mdn,  sub  ", true);
    }

    private void assertMobilityOnlyMatches(
            String services,
            boolean expected) {

        Account account = new Account();
        account.setServices(services);

        boolean matches = accountService.matchesServiceMode(
                account,
                "MOBILITY_ONLY"
        );

        if (expected) {
            assertTrue(matches);
        } else {
            assertFalse(matches);
        }
    }

    @Nested
    class PostgresRepositoryTests {

        @Test
        void searchAppliesFiltersInPostgreSql() {
            JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
            PostgresAccountRepository repository =
                    new PostgresAccountRepository(jdbcTemplate);
            when(jdbcTemplate.query(anyString(),
                    org.mockito.ArgumentMatchers.<RowMapper<Account>>any(),
                    any(Object[].class))).thenReturn(List.of());

            SearchCriteria criteria = new SearchCriteria();
            criteria.setUsername("José");
            criteria.setServiceMode("MOBILITY_ONLY");

            repository.searchAccounts(criteria);

            ArgumentCaptor<String> sql =
                    ArgumentCaptor.forClass(String.class);
            verify(jdbcTemplate).query(sql.capture(),
                    org.mockito.ArgumentMatchers.<RowMapper<Account>>any(),
                    any(Object[].class));
            assertTrue(sql.getValue().contains("POSITION(? IN"));
            assertTrue(sql.getValue().contains("service_category"));
            assertTrue(sql.getValue().contains(" ~ ?"));
            assertTrue(sql.getValue().contains("ORDER BY id"));
        }

        @Test
        void reserveUpdatesOnlyAvailableRowsAndReadsPersistedAccount() {
            JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
            PostgresAccountRepository repository =
                    new PostgresAccountRepository(jdbcTemplate);
            Account persistedAccount = new Account();
            persistedAccount.setAccountId("acct-1");
            persistedAccount.setAvailability("RESERVED");
            when(jdbcTemplate.update(anyString(), any(Object[].class)))
                    .thenReturn(1);
            when(jdbcTemplate.query(anyString(),
                    org.mockito.ArgumentMatchers.<RowMapper<Account>>any(),
                    any(Object[].class))).thenReturn(List.of(persistedAccount));

            Account result = repository.updateAvailability(
                    "acct-1",
                    "RESERVED"
            );

            ArgumentCaptor<String> sql =
                    ArgumentCaptor.forClass(String.class);
            ArgumentCaptor<Object[]> parameters =
                    ArgumentCaptor.forClass(Object[].class);
            verify(jdbcTemplate).update(sql.capture(), parameters.capture());
            assertTrue(sql.getValue().contains(
                    "UPPER(TRIM(COALESCE(availability, ''))) = ?"));
            assertArrayEquals(
                    new Object[] {
                            "RESERVED", "RESERVED", "acct-1", "AVAILABLE"
                    },
                    parameters.getValue()
            );
            assertEquals("RESERVED", result.getAvailability());
        }
    }
}
