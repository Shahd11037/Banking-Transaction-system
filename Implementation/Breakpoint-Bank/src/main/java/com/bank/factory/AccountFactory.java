package com.bank.factory;

import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.model.CheckingAccount;
import com.bank.model.Customer;
import com.bank.model.SavingsAccount;
import com.bank.strategy.CheckingFeeStrategy;
import com.bank.strategy.SavingsInterestStrategy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Factory class responsible for instantiating concrete {@link Account} subtypes
 * with appropriate default strategies and configurations.
 */
public final class AccountFactory {

    private AccountFactory() {
    }

    /**
     * Creates a new account of the given type with default strategy and current timestamp.
     *
     * @param type           account type (SAVINGS or CHECKING)
     * @param accountNumber  unique account number
     * @param owner          account owner
     * @param initialBalance starting balance
     * @return concrete {@link Account} instance
     */
    public static Account createAccount(AccountType type,
                                        String accountNumber,
                                        Customer owner,
                                        BigDecimal initialBalance) {
        return createAccount(type, accountNumber, owner, initialBalance,
                CheckingAccount.DEFAULT_OVERDRAFT_LIMIT, LocalDateTime.now());
    }

    /**
     * Creates an account with explicit overdraft limit and creation timestamp
     * (commonly used when hydrating accounts from persistence).
     *
     * @param type           account type
     * @param accountNumber  unique account number
     * @param owner          account owner
     * @param initialBalance starting or persisted balance
     * @param overdraftLimit overdraft limit (used for CHECKING accounts)
     * @param createdAt      account creation timestamp
     * @return concrete {@link Account} instance
     */
    public static Account createAccount(AccountType type,
                                        String accountNumber,
                                        Customer owner,
                                        BigDecimal initialBalance,
                                        BigDecimal overdraftLimit,
                                        LocalDateTime createdAt) {
        if (type == null) {
            throw new IllegalArgumentException("AccountType must not be null");
        }
        return switch (type) {
            case SAVINGS -> new SavingsAccount(
                    accountNumber,
                    initialBalance,
                    owner,
                    createdAt,
                    new SavingsInterestStrategy());
            case CHECKING -> new CheckingAccount(
                    accountNumber,
                    initialBalance,
                    owner,
                    overdraftLimit != null ? overdraftLimit : CheckingAccount.DEFAULT_OVERDRAFT_LIMIT,
                    createdAt,
                    new CheckingFeeStrategy());
        };
    }
}
