package com.team.accountfinder.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.team.accountfinder.model.Account;
import com.team.accountfinder.service.AccountService;

@RestController
public class AccountApiController {

    @Autowired
    private AccountService accountService;

    @GetMapping("/api/accounts")
    public List<Account> getAllAccounts() {

        return accountService.getAllAccounts();
    }
}