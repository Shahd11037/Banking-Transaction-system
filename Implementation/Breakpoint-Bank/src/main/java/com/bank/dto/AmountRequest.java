package com.bank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Request payload containing a positive monetary amount for deposit or withdrawal.
 */
public class AmountRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    private BigDecimal amount;

    /** @return monetary amount */
    public BigDecimal getAmount() {
        return amount;
    }

    /** @param amount monetary amount */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
