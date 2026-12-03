package com.bank.model;

import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidAmountException;
import com.bank.strategy.CheckingFeeStrategy;
import com.bank.strategy.SavingsInterestStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    private Customer sampleCustomer() {
        return new Customer(1, "Alice Smith", "01000000001");
    }

    @Test
    void savingsAccountDepositWithdrawAndInterest() throws Exception {
        SavingsAccount account = new SavingsAccount("ACC001", new BigDecimal("1200.00"), sampleCustomer());
        assertEquals(AccountType.SAVINGS, account.getType());
        assertEquals(new BigDecimal("0.00"), account.getOverdraftLimit());

        account.deposit(new BigDecimal("300.00"));
        assertEquals(new BigDecimal("1500.00"), account.getBalance());

        account.withdraw(new BigDecimal("300.00"));
        assertEquals(new BigDecimal("1200.00"), account.getBalance());

        BigDecimal interest = account.applyMonthlyAdjustment();
        // 1200 * 0.03 / 12 = 3.00
        assertEquals(new BigDecimal("3.00"), interest);
        assertEquals(new BigDecimal("1203.00"), account.getBalance());
    }

    @Test
    void savingsAccountRejectsOverdraftAndInvalidAmounts() {
        SavingsAccount account = new SavingsAccount("ACC002", new BigDecimal("100.00"), sampleCustomer());

        assertThrows(InvalidAmountException.class, () -> account.deposit(BigDecimal.ZERO));
        assertThrows(InvalidAmountException.class, () -> account.deposit(new BigDecimal("-5.00")));
        assertThrows(InvalidAmountException.class, () -> account.withdraw(null));
        assertThrows(InsufficientFundsException.class, () -> account.withdraw(new BigDecimal("100.01")));
    }

    @Test
    void checkingAccountOverdraftAndExcessWithdrawalFees() throws Exception {
        CheckingAccount account = new CheckingAccount("ACC003", new BigDecimal("100.00"), sampleCustomer());
        assertEquals(AccountType.CHECKING, account.getType());
        assertEquals(new BigDecimal("1000.00"), account.getOverdraftLimit());

        // 5 free withdrawals
        for (int i = 0; i < CheckingFeeStrategy.DEFAULT_FREE_WITHDRAWALS; i++) {
            account.withdraw(new BigDecimal("10.00"));
        }
        assertEquals(BigDecimal.ZERO.setScale(2), account.applyMonthlyAdjustment());

        // 7 withdrawals -> 2 excess -> -10.00 fee
        for (int i = 0; i < 7; i++) {
            account.withdraw(new BigDecimal("10.00"));
        }
        assertEquals(7, account.getMonthlyWithdrawalCount());
        BigDecimal fee = account.applyMonthlyAdjustment();
        assertEquals(new BigDecimal("-10.00"), fee);
        assertEquals(0, account.getMonthlyWithdrawalCount());

        // Can use overdraft up to -1000.00, not beyond
        assertThrows(InsufficientFundsException.class, () -> account.withdraw(new BigDecimal("2000.00")));
    }

    @Test
    void strategiesHandleEdgeCasesAndEquality() {
        SavingsInterestStrategy savingsStrategy = new SavingsInterestStrategy(new BigDecimal("0.06"));
        assertEquals(new BigDecimal("0.06"), savingsStrategy.getAnnualRate());
        assertEquals(new BigDecimal("0.00"), savingsStrategy.calculateAdjustment(null));

        CheckingFeeStrategy feeStrategy = new CheckingFeeStrategy(3, new BigDecimal("2.50"));
        assertEquals(3, feeStrategy.getFreeWithdrawals());
        assertEquals(new BigDecimal("2.50"), feeStrategy.getFeePerExcessWithdrawal());

        Customer c1 = new Customer(1, "Bob", "123");
        Customer c2 = new Customer(1, "Bob", "123");
        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
        assertTrue(c1.toString().contains("Bob"));

        Transaction tx1 = new Transaction(10, TransactionType.DEPOSIT, new BigDecimal("50"), LocalDateTime.now(), "ACC1");
        Transaction tx2 = new Transaction(10, TransactionType.DEPOSIT, new BigDecimal("50.00"), tx1.getDate(), "ACC1");
        assertEquals(tx1, tx2);
        assertEquals(tx1.hashCode(), tx2.hashCode());
    }
}
