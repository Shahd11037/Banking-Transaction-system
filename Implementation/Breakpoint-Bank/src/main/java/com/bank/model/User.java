package com.bank.model;

import java.util.Objects;

/**
 * Represents an authenticated user account in the banking system.
 */
public class User {

    private int id;
    private String username;
    private String passwordHash;
    private Role role;
    private int failedAttempts;
    private boolean locked;
    private Integer customerId;

    /**
     * Default constructor.
     */
    public User() {
    }

    /**
     * Constructs a User with all fields.
     *
     * @param id             database identifier
     * @param username       unique username
     * @param passwordHash   BCrypt password hash
     * @param role           authorization role
     * @param failedAttempts consecutive failed login attempts
     * @param locked         whether the account is locked
     * @param customerId     associated customer ID (nullable for ADMIN)
     */
    public User(int id,
                String username,
                String passwordHash,
                Role role,
                int failedAttempts,
                boolean locked,
                Integer customerId) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.failedAttempts = failedAttempts;
        this.locked = locked;
        this.customerId = customerId;
    }

    /** @return user database ID */
    public int getId() {
        return id;
    }

    /** @param id user database ID */
    public void setId(int id) {
        this.id = id;
    }

    /** @return unique username */
    public String getUsername() {
        return username;
    }

    /** @param username unique username */
    public void setUsername(String username) {
        this.username = username;
    }

    /** @return BCrypt password hash */
    public String getPasswordHash() {
        return passwordHash;
    }

    /** @param passwordHash BCrypt password hash */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /** @return user role */
    public Role getRole() {
        return role;
    }

    /** @param role user role */
    public void setRole(Role role) {
        this.role = role;
    }

    /** @return consecutive failed login attempts */
    public int getFailedAttempts() {
        return failedAttempts;
    }

    /** @param failedAttempts consecutive failed login attempts */
    public void setFailedAttempts(int failedAttempts) {
        this.failedAttempts = failedAttempts;
    }

    /** @return true if account is locked */
    public boolean isLocked() {
        return locked;
    }

    /** @param locked lock status */
    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    /** @return associated customer ID, or null for admin users */
    public Integer getCustomerId() {
        return customerId;
    }

    /** @param customerId associated customer ID */
    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof User user)) {
            return false;
        }
        return id == user.id
                && Objects.equals(username, user.username)
                && role == user.role
                && Objects.equals(customerId, user.customerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username, role, customerId);
    }

    @Override
    public String toString() {
        return "User{id=" + id
                + ", username='" + username + '\''
                + ", role=" + role
                + ", failedAttempts=" + failedAttempts
                + ", locked=" + locked
                + ", customerId=" + customerId
                + '}';
    }
}
