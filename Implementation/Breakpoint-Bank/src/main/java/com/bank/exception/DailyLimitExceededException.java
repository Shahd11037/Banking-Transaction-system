package com.bank.exception;

/**
 * Thrown when cumulative daily withdrawals and outgoing transfers exceed the daily limit.
 */
public class DailyLimitExceededException extends BankException {

    /**
     * Creates a new DailyLimitExceededException.
     *
     * @param message explanation of the daily limit breach
     */
    public DailyLimitExceededException(String message) {
        super(message);
    }
}
