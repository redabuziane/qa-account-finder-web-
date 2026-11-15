package com.team.accountfinder.exception;

public class AccountRepositoryException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AccountRepositoryException(String message) {
        super(message);
    }

    public AccountRepositoryException(
            String message,
            Throwable cause) {

        super(message, cause);
    }
}