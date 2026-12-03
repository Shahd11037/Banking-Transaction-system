package com.bank.exception;

/**
 * Thrown when a requested bank account cannot be found.
 */
public class AccountNotFoundException extends BankException {

    /**
     * Creates a new AccountNotFoundException.
     *
     * @param message explanation including the missing account identifier
     */
    public AccountNotFoundException(String message) {
        super(message);
    }
}
