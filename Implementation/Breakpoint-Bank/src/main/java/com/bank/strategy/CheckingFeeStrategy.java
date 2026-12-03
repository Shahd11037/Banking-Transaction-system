package com.bank.strategy;

import com.bank.model.Account;
import com.bank.model.CheckingAccount;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calculates monthly withdrawal fees for checking accounts beyond the free withdrawal allowance.
 */
public class CheckingFeeStrategy implements FeeInterestStrategy {

    /** Default number of free withdrawals allowed per month. */
    public static final int DEFAULT_FREE_WITHDRAWALS = 5;
    /** Default fee charged per withdrawal exceeding the free limit. */
    public static final BigDecimal DEFAULT_EXCESS_FEE = new BigDecimal("5.00");
    private static final int MONEY_SCALE = 2;

    private final int freeWithdrawals;
    private final BigDecimal feePerExcessWithdrawal;

    /**
     * Creates a strategy with default 5 free withdrawals and 5.00 fee per excess withdrawal.
     */
    public CheckingFeeStrategy() {
        this(DEFAULT_FREE_WITHDRAWALS, DEFAULT_EXCESS_FEE);
    }

    /**
     * Creates a strategy with custom free withdrawal count and excess fee.
     *
     * @param freeWithdrawals        number of free withdrawals per month
     * @param feePerExcessWithdrawal fee charged for each withdrawal beyond the limit
     */
    public CheckingFeeStrategy(int freeWithdrawals, BigDecimal feePerExcessWithdrawal) {
        if (freeWithdrawals < 0) {
            throw new IllegalArgumentException("Free withdrawals must be non-negative");
        }
        if (feePerExcessWithdrawal == null || feePerExcessWithdrawal.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Fee must be non-negative");
        }
        this.freeWithdrawals = freeWithdrawals;
        this.feePerExcessWithdrawal = feePerExcessWithdrawal.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    /** @return free monthly withdrawal allowance */
    public int getFreeWithdrawals() {
        return freeWithdrawals;
    }

    /** @return fee charged per withdrawal above the free allowance */
    public BigDecimal getFeePerExcessWithdrawal() {
        return feePerExcessWithdrawal;
    }

    @Override
    public BigDecimal calculateAdjustment(Account account) {
        if (!(account instanceof CheckingAccount checking)) {
            return BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        }
        int excessCount = checking.getMonthlyWithdrawalCount() - freeWithdrawals;
        if (excessCount <= 0) {
            return BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        }
        return feePerExcessWithdrawal
                .multiply(BigDecimal.valueOf(excessCount))
                .negate()
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
