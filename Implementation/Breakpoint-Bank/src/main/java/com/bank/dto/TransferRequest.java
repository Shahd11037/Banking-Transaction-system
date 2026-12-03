package com.bank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Request payload for transferring funds between two accounts.
 */
public class TransferRequest {

    @NotBlank(message = "Source account number is required")
    private String fromAccountNumber;

    @NotBlank(message = "Destination account number is required")
    private String toAccountNumber;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    private BigDecimal amount;

    /** @return source account number */
    public String getFromAccountNumber() {
        return fromAccountNumber;
    }

    /** @param fromAccountNumber source account number */
    public void setFromAccountNumber(String fromAccountNumber) {
        this.fromAccountNumber = fromAccountNumber;
    }

    /** @return destination account number */
    public String getToAccountNumber() {
        return toAccountNumber;
    }

    /** @param toAccountNumber destination account number */
    public void setToAccountNumber(String toAccountNumber) {
        this.toAccountNumber = toAccountNumber;
    }

    /** @return transfer amount */
    public BigDecimal getAmount() {
        return amount;
    }

    /** @param amount transfer amount */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
