package com.team.accountfinder.controller;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.team.accountfinder.model.Account;
import com.team.accountfinder.model.SearchCriteria;
import com.team.accountfinder.service.AccountService;

@RestController
public class AccountApiController {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(AccountApiController.class);

    private final AccountService accountService;

    public AccountApiController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/api/accounts")
    public List<Account> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    @GetMapping("/api/search")
    public List<Account> searchAccounts(
    		@RequestParam(required = false) String brand,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String internetB1,
            @RequestParam(required = false) String mobileNumber,
            @RequestParam(required = false) String customerType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String internetPlatform,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String availability,
                @RequestParam(required = false) String serviceMode,
                @RequestParam(required = false) List<String> services) {


        SearchCriteria criteria = new SearchCriteria();
        criteria.setBrand(brand);
        criteria.setUsername(username);
        criteria.setInternetB1(internetB1);
        criteria.setMobileNumber(mobileNumber);
        criteria.setCustomerType(customerType);
        criteria.setStatus(status);
        criteria.setInternetPlatform(internetPlatform);
        criteria.setProvince(province);
        criteria.setAvailability(availability);
        criteria.setServiceMode(serviceMode);

        List<String> selectedServices =
                services == null
                        ? Collections.emptyList()
                        : services;

        LOGGER.info(
                "Account search request received: serviceMode={}, services={}",
                serviceMode,
                selectedServices
        );

        criteria.setInternetRequired(
                containsService(selectedServices, "INTERNET")
        );

        criteria.setTvRequired(
                containsService(selectedServices, "TV")
        );

        criteria.setMobilityRequired(
                containsService(selectedServices, "MOBILITY")
        );

        criteria.setPhoneRequired(
                containsService(selectedServices, "PHONE")
        );

        criteria.setSubscriptionRequired(
                containsService(selectedServices, "SUBSCRIPTION")
        );

        return accountService.searchAccounts(criteria);
    }

    private boolean containsService(
            List<String> selectedServices,
            String expectedService) {

        return selectedServices.stream()
                .anyMatch(service ->
                        expectedService.equalsIgnoreCase(service)
                );
    }
    @PutMapping("/api/accounts/{accountId}/availability")
    public Account updateAvailability(
            @PathVariable String accountId,
            @RequestBody Map<String, String> request) {

        String availability =
                request.get("availability");

        try {

            return accountService.updateAvailability(
                    accountId,
                    availability
            );

        } catch (IllegalStateException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    exception.getMessage(),
                    exception
            );

        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage(),
                    exception
            );
        }
    }
}