package com.team.accountfinder.repository;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.team.accountfinder.model.Account;

@Component
@Profile("postgres")
public class PostgresReadTest implements CommandLineRunner {

    private final PostgresAccountRepository repository;

    public PostgresReadTest(
            PostgresAccountRepository repository) {

        this.repository = repository;
    }

    @Override
    public void run(String... args) {

        List<Account> accounts =
                repository.findAllAccounts();

        System.out.println(
                "===================================="
        );

        System.out.println(
                "POSTGRESQL READ TEST"
        );

        System.out.println(
                "Accounts retrieved: " + accounts.size()
        );

        System.out.println(
                "===================================="
        );
    }
}