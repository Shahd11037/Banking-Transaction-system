package com.bank.factory;

import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.model.CheckingAccount;
import com.bank.model.Customer;
import com.bank.model.SavingsAccount;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AccountFactoryTest {

    @Test
    void createsSavingsAndCheckingAccounts() {
        Customer owner = new Customer(1, "Jane Doe", "01012345678");

        Account savings = AccountFactory.createAccount(
                AccountType.SAVINGS, "ACC100", owner, new BigDecimal("500.00"));
        assertInstanceOf(SavingsAccount.class, savings);
        assertEquals(AccountType.SAVINGS, savings.getType());
        assertEquals(new BigDecimal("500.00"), savings.getBalance());

        Account checking = AccountFactory.createAccount(
                AccountType.CHECKING, "ACC200", owner, new BigDecimal("250.00"),
                new BigDecimal("1500.00"), LocalDateTime.now());
        assertInstanceOf(CheckingAccount.class, checking);
        assertEquals(AccountType.CHECKING, checking.getType());
        assertEquals(new BigDecimal("1500.00"), checking.getOverdraftLimit());
    }

    @Test
    void throwsOnNullType() {
        Customer owner = new Customer(1, "Jane Doe", "01012345678");
        assertThrows(IllegalArgumentException.class,
                () -> AccountFactory.createAccount(null, "ACC300", owner, BigDecimal.TEN));
    }
}
