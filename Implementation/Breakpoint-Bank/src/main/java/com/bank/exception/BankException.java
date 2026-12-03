package com.bank.exception;

/**
 * Base checked exception for all domain and business errors in the banking system.
 */
public class BankException extends Exception {

    /**
     * Creates a new BankException with a descriptive message.
     *
     * @param message detail message explaining the failure
     */
    public BankException(String message) {
        super(message);
    }

    /**
     * Creates a new BankException with a message and underlying cause.
     *
     * @param message detail message explaining the failure
     * @param cause   underlying exception cause
     */
    public BankException(String message, Throwable cause) {
        super(message, cause);
    }
}
