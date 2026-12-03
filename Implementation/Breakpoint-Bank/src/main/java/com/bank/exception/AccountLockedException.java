package com.bank.exception;

/**
 * Thrown when a user attempts to authenticate against a locked user account.
 */
public class AccountLockedException extends BankException {

    /**
     * Creates a new AccountLockedException.
     *
     * @param message explanation that the account is locked
     */
    public AccountLockedException(String message) {
        super(message);
    }
}
