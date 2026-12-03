package com.bank.exception;

/**
 * Thrown when authentication fails due to invalid credentials or unauthorized access.
 */
public class AuthenticationException extends BankException {

    /**
     * Creates a new AuthenticationException.
     *
     * @param message explanation of the authentication failure
     */
    public AuthenticationException(String message) {
        super(message);
    }
}
