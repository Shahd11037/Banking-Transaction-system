package com.bank.model;

import com.bank.strategy.FeeInterestStrategy;
import com.bank.strategy.SavingsInterestStrategy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Savings account that earns monthly interest and does not allow overdrafts.
 */
public class SavingsAccount extends Account {

    /**
     * Creates a SavingsAccount using the default 3% annual interest strategy.
     *
     * @param accountNumber  unique account number
     * @param initialBalance starting balance
     * @param owner          account owner
     */
    public SavingsAccount(String accountNumber, BigDecimal initialBalance, Customer owner) {
        this(accountNumber, initialBalance, owner, LocalDateTime.now(), new SavingsInterestStrategy());
    }

    /**
     * Creates a SavingsAccount with explicit creation timestamp and strategy.
     *
     * @param accountNumber      unique account number
     * @param initialBalance     starting balance
     * @param owner              account owner
     * @param createdAt          creation timestamp
     * @param adjustmentStrategy interest calculation strategy
     */
    public SavingsAccount(String accountNumber,
                          BigDecimal initialBalance,
                          Customer owner,
                          LocalDateTime createdAt,
                          FeeInterestStrategy adjustmentStrategy) {
        super(accountNumber, initialBalance, owner, createdAt, adjustmentStrategy);
        if (getBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Savings account cannot start with a negative balance");
        }
    }

    @Override
    public AccountType getType() {
        return AccountType.SAVINGS;
    }

    @Override
    public BigDecimal applyMonthlyAdjustment() {
        BigDecimal interest = normalizeMoney(getAdjustmentStrategy().calculateAdjustment(this));
        if (interest.compareTo(BigDecimal.ZERO) > 0) {
            setBalanceInternal(getBalance().add(interest));
        }
        return interest;
    }
}
