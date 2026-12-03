package com.bank.util;

import com.bank.exception.InvalidAmountException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Shared input and domain validation helpers.
 */
public final class ValidationUtil {

    private static final int MONEY_SCALE = 2;

    private ValidationUtil() {
    }

    /**
     * Validates that an amount is non-null and strictly greater than zero.
     *
     * @param amount amount to check
     * @return normalized BigDecimal with scale 2 and HALF_UP rounding
     * @throws InvalidAmountException if null or <= 0
     */
    public static BigDecimal requirePositiveAmount(BigDecimal amount) throws InvalidAmountException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero");
        }
        return amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * Validates that a non-negative initial amount is not null and not negative.
     *
     * @param amount initial balance amount
     * @return normalized BigDecimal with scale 2 and HALF_UP rounding
     * @throws InvalidAmountException if null or < 0
     */
    public static BigDecimal requireNonNegativeAmount(BigDecimal amount) throws InvalidAmountException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidAmountException("Initial balance must be zero or greater");
        }
        return amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * Validates that a required string is non-null and non-blank.
     *
     * @param value     string value
     * @param fieldName logical field name for error reporting
     * @return trimmed string
     */
    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }
}
