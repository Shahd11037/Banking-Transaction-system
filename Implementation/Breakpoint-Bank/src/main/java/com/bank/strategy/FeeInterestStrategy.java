package com.bank.strategy;

import com.bank.model.Account;

import java.math.BigDecimal;

/**
 * Strategy interface for calculating monthly interest or fee adjustments on an account.
 */
public interface FeeInterestStrategy {

    /**
     * Calculates the signed monthly adjustment amount for the given account.
     * Positive values represent interest credited; negative values represent fees deducted.
     *
     * @param account target bank account
     * @return monthly adjustment amount scaled to 2 decimal places
     */
    BigDecimal calculateAdjustment(Account account);
}
