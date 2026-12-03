package com.bank.dto;

import com.bank.model.Account;
import com.bank.model.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * API response DTO representing a bank account summary.
 */
public class AccountResponse {

    private String accountNumber;
    private AccountType type;
    private BigDecimal balance;
    private BigDecimal overdraftLimit;
    private int customerId;
    private String ownerName;
    private String ownerPhone;
    private LocalDateTime createdAt;

    /**
     * Maps a domain {@link Account} to an {@link AccountResponse}.
     *
     * @param account domain account
     * @return response DTO
     */
    public static AccountResponse from(Account account) {
        AccountResponse dto = new AccountResponse();
        dto.setAccountNumber(account.getAccountNumber());
        dto.setType(account.getType());
        dto.setBalance(account.getBalance());
        dto.setOverdraftLimit(account.getOverdraftLimit());
        if (account.getOwner() != null) {
            dto.setCustomerId(account.getOwner().getId());
            dto.setOwnerName(account.getOwner().getName());
            dto.setOwnerPhone(account.getOwner().getPhone());
        }
        dto.setCreatedAt(account.getCreatedAt());
        return dto;
    }

    /** @return account number */
    public String getAccountNumber() {
        return accountNumber;
    }

    /** @param accountNumber account number */
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    /** @return account type */
    public AccountType getType() {
        return type;
    }

    /** @param type account type */
    public void setType(AccountType type) {
        this.type = type;
    }

    /** @return current balance */
    public BigDecimal getBalance() {
        return balance;
    }

    /** @param balance current balance */
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    /** @return overdraft limit */
    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    /** @param overdraftLimit overdraft limit */
    public void setOverdraftLimit(BigDecimal overdraftLimit) {
        this.overdraftLimit = overdraftLimit;
    }

    /** @return owner customer ID */
    public int getCustomerId() {
        return customerId;
    }

    /** @param customerId owner customer ID */
    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    /** @return owner full name */
    public String getOwnerName() {
        return ownerName;
    }

    /** @param ownerName owner full name */
    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    /** @return owner phone number */
    public String getOwnerPhone() {
        return ownerPhone;
    }

    /** @param ownerPhone owner phone number */
    public void setOwnerPhone(String ownerPhone) {
        this.ownerPhone = ownerPhone;
    }

    /** @return account creation timestamp */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** @param createdAt account creation timestamp */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
