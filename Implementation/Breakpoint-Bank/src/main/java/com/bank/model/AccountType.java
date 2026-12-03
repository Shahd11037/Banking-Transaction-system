package com.bank.model;

/**
 * Supported bank account types.
 */
public enum AccountType {
    /** Interest-bearing savings account with no overdraft. */
    SAVINGS,
    /** Checking account with overdraft limit and monthly withdrawal fee rules. */
    CHECKING
}
