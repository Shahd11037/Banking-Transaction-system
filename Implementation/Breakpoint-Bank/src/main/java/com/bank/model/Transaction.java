package com.bank.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Immutable-style domain model representing a single financial transaction entry.
 */
public class Transaction {

    private static final int MONEY_SCALE = 2;

    private int id;
    private TransactionType type;
    private BigDecimal amount;
    private LocalDateTime date;
    private String accountNumber;
    private String targetAccountNumber;

    /**
     * Default constructor.
     */
    public Transaction() {
    }

    /**
     * Constructs a Transaction with all fields.
     *
     * @param id                  database identifier
     * @param type                transaction type
     * @param amount              monetary amount (scaled to 2 decimal places)
     * @param date                timestamp of the transaction
     * @param accountNumber       primary account number
     * @param targetAccountNumber optional counterparty account number for transfers
     */
    public Transaction(int id,
                       TransactionType type,
                       BigDecimal amount,
                       LocalDateTime date,
                       String accountNumber,
                       String targetAccountNumber) {
        this.id = id;
        this.type = type;
        this.amount = amount != null ? amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP) : null;
        this.date = date;
        this.accountNumber = accountNumber;
        this.targetAccountNumber = targetAccountNumber;
    }

    /**
     * Constructs a Transaction without target account.
     *
     * @param id            database identifier
     * @param type          transaction type
     * @param amount        monetary amount
     * @param date          timestamp of the transaction
     * @param accountNumber primary account number
     */
    public Transaction(int id,
                       TransactionType type,
                       BigDecimal amount,
                       LocalDateTime date,
                       String accountNumber) {
        this(id, type, amount, date, accountNumber, null);
    }

    /** @return transaction ID */
    public int getId() {
        return id;
    }

    /** @param id transaction ID */
    public void setId(int id) {
        this.id = id;
    }

    /** @return transaction type */
    public TransactionType getType() {
        return type;
    }

    /** @param type transaction type */
    public void setType(TransactionType type) {
        this.type = type;
    }

    /** @return monetary amount */
    public BigDecimal getAmount() {
        return amount;
    }

    /** @param amount monetary amount */
    public void setAmount(BigDecimal amount) {
        this.amount = amount != null ? amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP) : null;
    }

    /** @return transaction date-time */
    public LocalDateTime getDate() {
        return date;
    }

    /** @param date transaction date-time */
    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    /** @return primary account number */
    public String getAccountNumber() {
        return accountNumber;
    }

    /** @param accountNumber primary account number */
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    /** @return optional target account number for transfers */
    public String getTargetAccountNumber() {
        return targetAccountNumber;
    }

    /** @param targetAccountNumber optional target account number */
    public void setTargetAccountNumber(String targetAccountNumber) {
        this.targetAccountNumber = targetAccountNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Transaction that)) {
            return false;
        }
        return id == that.id
                && type == that.type
                && Objects.equals(amount, that.amount)
                && Objects.equals(date, that.date)
                && Objects.equals(accountNumber, that.accountNumber)
                && Objects.equals(targetAccountNumber, that.targetAccountNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, type, amount, date, accountNumber, targetAccountNumber);
    }

    @Override
    public String toString() {
        return "Transaction{id=" + id
                + ", type=" + type
                + ", amount=" + amount
                + ", date=" + date
                + ", accountNumber='" + accountNumber + '\''
                + ", targetAccountNumber='" + targetAccountNumber + '\''
                + '}';
    }
}
