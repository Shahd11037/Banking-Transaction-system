package com.bank.strategy;

import com.bank.model.Account;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calculates monthly interest for savings accounts based on an annual interest rate.
 */
public class SavingsInterestStrategy implements FeeInterestStrategy {

    /** Default annual interest rate (3%). */
    public static final BigDecimal DEFAULT_ANNUAL_RATE = new BigDecimal("0.03");
    private static final BigDecimal MONTHS_IN_YEAR = BigDecimal.valueOf(12);
    private static final int MONEY_SCALE = 2;

    private final BigDecimal annualRate;

    /**
     * Creates a strategy using the default 3% annual interest rate.
     */
    public SavingsInterestStrategy() {
        this(DEFAULT_ANNUAL_RATE);
    }

    /**
     * Creates a strategy with a custom annual interest rate.
     *
     * @param annualRate annual interest rate (e.g., 0.03 for 3%)
     */
    public SavingsInterestStrategy(BigDecimal annualRate) {
        if (annualRate == null || annualRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Annual interest rate must be non-negative");
        }
        this.annualRate = annualRate;
    }

    /**
     * @return configured annual interest rate
     */
    public BigDecimal getAnnualRate() {
        return annualRate;
    }

    @Override
    public BigDecimal calculateAdjustment(Account account) {
        if (account == null || account.getBalance() == null
                || account.getBalance().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        }
        return account.getBalance()
                .multiply(annualRate)
                .divide(MONTHS_IN_YEAR, MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
