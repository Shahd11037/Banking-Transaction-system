package com.bank.model;

/**
 * Supported financial transaction types.
 */
public enum TransactionType {
    /** Money deposited into an account. */
    DEPOSIT,
    /** Money withdrawn from an account. */
    WITHDRAW,
    /** Money transferred between two accounts. */
    TRANSFER
}
