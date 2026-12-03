package com.bank.dto;

import com.bank.model.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Request payload for opening a new bank account.
 */
public class CreateAccountRequest {

    @NotNull(message = "Account type is required")
    private AccountType type;

    @NotNull(message = "Initial balance is required")
    @DecimalMin(value = "0.00", message = "Initial balance must be zero or greater")
    private BigDecimal initialBalance;

    private String ownerUsername;
    private String customerName;
    private String customerPhone;

    /** @return optional existing customer username (ADMIN only) */
    public String getOwnerUsername() {
        return ownerUsername;
    }

    /** @param ownerUsername optional existing customer username (ADMIN only) */
    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }

    /** @return requested account type */
    public AccountType getType() {
        return type;
    }

    /** @param type requested account type */
    public void setType(AccountType type) {
        this.type = type;
    }

    /** @return initial deposit balance */
    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    /** @param initialBalance initial deposit balance */
    public void setInitialBalance(BigDecimal initialBalance) {
        this.initialBalance = initialBalance;
    }

    /** @return customer name (used when admin creates account for a new customer) */
    public String getCustomerName() {
        return customerName;
    }

    /** @param customerName customer name */
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    /** @return customer phone (used when admin creates account for a new customer) */
    public String getCustomerPhone() {
        return customerPhone;
    }

    /** @param customerPhone customer phone */
    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }
}
