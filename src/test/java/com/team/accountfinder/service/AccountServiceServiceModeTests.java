package com.team.accountfinder.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.team.accountfinder.model.Account;

class AccountServiceServiceModeTests {

    private final AccountService accountService =
            new AccountService();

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
}
