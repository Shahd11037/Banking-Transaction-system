package com.bank.security;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Password hashing and verification utility powered by BCrypt.
 */
public final class PasswordUtil {

    private static final int BCRYPT_WORK_FACTOR = 10;

    private PasswordUtil() {
    }

    /**
     * Hashes a plain-text password using BCrypt with a random salt.
     *
     * @param plainPassword plain-text password
     * @return BCrypt hash string
     */
    public static String hash(String plainPassword) {
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Password must not be blank");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(BCRYPT_WORK_FACTOR));
    }

    /**
     * Verifies a plain-text password against a stored BCrypt hash.
     *
     * @param plainPassword candidate plain-text password
     * @param hashedPassword stored BCrypt hash
     * @return true if the password matches the hash
     */
    public static boolean verify(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null || hashedPassword.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
