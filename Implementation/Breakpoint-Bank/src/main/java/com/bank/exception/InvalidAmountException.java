package com.bank.exception;

/**
 * Thrown when a monetary amount is null, zero, or negative.
 */
public class InvalidAmountException extends BankException {

    /**
     * Creates a new InvalidAmountException.
     *
     * @param message explanation of the invalid amount
     */
    public InvalidAmountException(String message) {
        super(message);
    }
}
