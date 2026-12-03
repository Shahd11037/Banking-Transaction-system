package com.bank.model;

/**
 * User authorization roles within the banking system.
 */
public enum Role {
    /** System administrator with access to all accounts, audit logs, and interest batch. */
    ADMIN,
    /** Bank customer with access only to their own accounts. */
    CUSTOMER
}
