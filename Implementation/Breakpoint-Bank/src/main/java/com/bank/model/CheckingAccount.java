package com.bank.model;

import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidAmountException;
import com.bank.strategy.CheckingFeeStrategy;
import com.bank.strategy.FeeInterestStrategy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Checking account supporting an overdraft limit and monthly excess-withdrawal fees.
 */
public class CheckingAccount extends Account {

    /** Default overdraft limit for checking accounts. */
    public static final BigDecimal DEFAULT_OVERDRAFT_LIMIT = new BigDecimal("1000.00");

    private final BigDecimal overdraftLimit;
    private int monthlyWithdrawalCount;

    /**
     * Creates a CheckingAccount with default overdraft limit (1000.00) and fee strategy.
     *
     * @param accountNumber  unique account number
     * @param initialBalance starting balance
     * @param owner          account owner
     */
    public CheckingAccount(String accountNumber, BigDecimal initialBalance, Customer owner) {
        this(accountNumber, initialBalance, owner, DEFAULT_OVERDRAFT_LIMIT,
                LocalDateTime.now(), new CheckingFeeStrategy());
    }

    /**
     * Creates a CheckingAccount with custom overdraft limit, timestamp, and fee strategy.
     *
     * @param accountNumber      unique account number
     * @param initialBalance     starting balance
     * @param owner              account owner
     * @param overdraftLimit     maximum negative balance allowed
     * @param createdAt          creation timestamp
     * @param adjustmentStrategy fee calculation strategy
     */
    public CheckingAccount(String accountNumber,
                           BigDecimal initialBalance,
                           Customer owner,
                           BigDecimal overdraftLimit,
                           LocalDateTime createdAt,
                           FeeInterestStrategy adjustmentStrategy) {
        super(accountNumber, initialBalance, owner, createdAt, adjustmentStrategy);
        if (overdraftLimit == null || overdraftLimit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Overdraft limit must be non-negative");
        }
        this.overdraftLimit = normalizeMoney(overdraftLimit);
        this.monthlyWithdrawalCount = 0;
    }

    @Override
    public AccountType getType() {
        return AccountType.CHECKING;
    }

    @Override
    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    public void withdraw(BigDecimal amount) throws InvalidAmountException, InsufficientFundsException {
        super.withdraw(amount);
        monthlyWithdrawalCount++;
    }

    @Override
    public BigDecimal applyMonthlyAdjustment() {
        BigDecimal adjustment = normalizeMoney(getAdjustmentStrategy().calculateAdjustment(this));
        if (adjustment.compareTo(BigDecimal.ZERO) != 0) {
            setBalanceInternal(getBalance().add(adjustment));
        }
        monthlyWithdrawalCount = 0;
        return adjustment;
    }

    /** @return number of withdrawals recorded in the current monthly cycle */
    public int getMonthlyWithdrawalCount() {
        return monthlyWithdrawalCount;
    }

    /**
     * Sets the monthly withdrawal count (used when reconstructing state).
     *
     * @param monthlyWithdrawalCount non-negative withdrawal count
     */
    public void setMonthlyWithdrawalCount(int monthlyWithdrawalCount) {
        if (monthlyWithdrawalCount < 0) {
            throw new IllegalArgumentException("Monthly withdrawal count cannot be negative");
        }
        this.monthlyWithdrawalCount = monthlyWithdrawalCount;
    }
}
