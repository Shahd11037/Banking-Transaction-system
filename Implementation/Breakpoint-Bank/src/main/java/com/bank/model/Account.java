package com.bank.model;

import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidAmountException;
import com.bank.strategy.FeeInterestStrategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Abstract base class representing a bank account with encapsulated balance management
 * and polymorphic monthly adjustment behavior.
 */
public abstract class Account {

    protected static final int MONEY_SCALE = 2;

    private final String accountNumber;
    private BigDecimal balance;
    private final Customer owner;
    private final LocalDateTime createdAt;
    private final FeeInterestStrategy adjustmentStrategy;

    /**
     * Constructs an Account with an explicit strategy and creation timestamp.
     *
     * @param accountNumber      unique account identifier
     * @param initialBalance     starting balance (scaled to 2 decimals)
     * @param owner              account owner
     * @param createdAt          account creation timestamp
     * @param adjustmentStrategy strategy used for monthly interest/fee calculation
     */
    protected Account(String accountNumber,
                      BigDecimal initialBalance,
                      Customer owner,
                      LocalDateTime createdAt,
                      FeeInterestStrategy adjustmentStrategy) {
        this.accountNumber = Objects.requireNonNull(accountNumber, "Account number must not be null");
        this.owner = Objects.requireNonNull(owner, "Owner must not be null");
        this.balance = normalizeMoney(initialBalance != null ? initialBalance : BigDecimal.ZERO);
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.adjustmentStrategy = Objects.requireNonNull(adjustmentStrategy, "Strategy must not be null");
    }

    /**
     * Returns the concrete type of this account.
     *
     * @return account type enum
     */
    public abstract AccountType getType();

    /**
     * Applies the monthly interest or fee adjustment to this account's balance.
     *
     * @return the signed adjustment amount that was applied
     */
    public abstract BigDecimal applyMonthlyAdjustment();

    /**
     * Returns the overdraft limit permitted for this account (zero by default).
     *
     * @return overdraft limit scaled to 2 decimal places
     */
    public BigDecimal getOverdraftLimit() {
        return BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * Deposits a positive monetary amount into this account.
     *
     * @param amount amount to deposit
     * @throws InvalidAmountException if amount is null or less than or equal to zero
     */
    public void deposit(BigDecimal amount) throws InvalidAmountException {
        BigDecimal normalized = validatePositiveAmount(amount);
        this.balance = normalizeMoney(this.balance.add(normalized));
    }

    /**
     * Withdraws a positive monetary amount from this account if sufficient funds are available.
     *
     * @param amount amount to withdraw
     * @throws InvalidAmountException     if amount is null or less than or equal to zero
     * @throws InsufficientFundsException if amount exceeds available balance plus overdraft
     */
    public void withdraw(BigDecimal amount) throws InvalidAmountException, InsufficientFundsException {
        BigDecimal normalized = validatePositiveAmount(amount);
        BigDecimal available = normalizeMoney(this.balance.add(getOverdraftLimit()));
        if (normalized.compareTo(available) > 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds in account " + accountNumber
                            + ". Available: " + available + ", requested: " + normalized);
        }
        this.balance = normalizeMoney(this.balance.subtract(normalized));
    }

    /**
     * Validates that the provided monetary amount is strictly positive.
     *
     * @param amount candidate amount
     * @return normalized BigDecimal with scale 2 and HALF_UP rounding
     * @throws InvalidAmountException if null or <= 0
     */
    protected BigDecimal validatePositiveAmount(BigDecimal amount) throws InvalidAmountException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero");
        }
        return normalizeMoney(amount);
    }

    /**
     * Normalizes a monetary value to 2 decimal places using HALF_UP rounding.
     *
     * @param value monetary value
     * @return normalized BigDecimal
     */
    protected static BigDecimal normalizeMoney(BigDecimal value) {
        return value.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * Updates the balance directly (used by subclasses during monthly adjustments or DB hydration).
     *
     * @param newBalance new account balance
     */
    protected void setBalanceInternal(BigDecimal newBalance) {
        this.balance = normalizeMoney(newBalance);
    }

    /** @return unique account number */
    public String getAccountNumber() {
        return accountNumber;
    }

    /** @return current account balance */
    public BigDecimal getBalance() {
        return balance;
    }

    /** @return account owner */
    public Customer getOwner() {
        return owner;
    }

    /** @return account creation timestamp */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** @return monthly fee/interest strategy */
    public FeeInterestStrategy getAdjustmentStrategy() {
        return adjustmentStrategy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Account account)) {
            return false;
        }
        return Objects.equals(accountNumber, account.accountNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(accountNumber);
    }

    @Override
    public String toString() {
        return getType() + "Account{accountNumber='" + accountNumber
                + "', balance=" + balance
                + ", owner=" + owner.getName() + "}";
    }
}
