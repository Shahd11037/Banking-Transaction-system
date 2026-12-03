package com.bank.exception;

/**
 * Thrown when an account does not have sufficient balance (including overdraft if applicable).
 */
public class InsufficientFundsException extends BankException {

    /**
     * Creates a new InsufficientFundsException.
     *
     * @param message explanation of the insufficient funds condition
     */
    public InsufficientFundsException(String message) {
        super(message);
    }
}
