package com.bank.util;

import java.security.SecureRandom;

/**
 * Generates unique, human-readable bank account numbers.
 */
public final class AccountNumberGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String PREFIX = "ACC";
    private static final int DIGIT_BOUND = 1_000_000_000;

    private AccountNumberGenerator() {
    }

    /**
     * Generates a 12-character account number prefixed with {@code ACC}.
     *
     * @return generated account number
     */
    public static String generate() {
        int digits = RANDOM.nextInt(DIGIT_BOUND);
        return String.format("%s%09d", PREFIX, digits);
    }
}
