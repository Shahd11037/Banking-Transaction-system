package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.CustomerDAO;
import com.bank.dao.DBConnection;
import com.bank.dao.TransactionDAO;
import com.bank.dao.UserDAO;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.BankException;
import com.bank.exception.DailyLimitExceededException;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidAmountException;
import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.model.CheckingAccount;
import com.bank.model.Customer;
import com.bank.model.Role;
import com.bank.model.SavingsAccount;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import com.bank.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BankServiceTest {

    @Mock
    private DBConnection dbConnection;
    @Mock
    private CustomerDAO customerDAO;
    @Mock
    private AccountDAO accountDAO;
    @Mock
    private TransactionDAO transactionDAO;
    @Mock
    private UserDAO userDAO;
    @Mock
    private AuditService auditService;
    @Mock
    private FraudDetectionService fraudDetectionService;
    @Mock
    private Connection connection;

    private BankService bankService;

    @BeforeEach
    void setUp() throws Exception {
        lenient().when(dbConnection.getConnection()).thenReturn(connection);
        lenient().when(connection.getAutoCommit()).thenReturn(true);
        bankService = new BankService(
                dbConnection, customerDAO, accountDAO, transactionDAO, userDAO,
                auditService, fraudDetectionService, BankService.DEFAULT_DAILY_LIMIT);
    }

    @Test
    void createAccountPersistsCustomerAccountAndInitialDeposit() throws Exception {
        Customer owner = new Customer("Ali Hassan", "01011112222");
        doAnswer(inv -> {
            Customer c = inv.getArgument(1);
            c.setId(42);
            return c;
        }).when(customerDAO).insert(eq(connection), any(Customer.class));

        Account created = bankService.createAccount(owner, AccountType.SAVINGS, new BigDecimal("500.00"), "admin");

        assertNotNull(created.getAccountNumber());
        assertEquals(new BigDecimal("500.00"), created.getBalance());
        assertEquals(42, owner.getId());
        verify(accountDAO).insert(eq(connection), any(Account.class));
        verify(transactionDAO).insert(eq(connection), any(Transaction.class));
        verify(connection).commit();
        verify(connection).setAutoCommit(false);
        verify(connection).setAutoCommit(true);
        assertTrue(bankService.getAccountCacheSnapshot().containsKey(created.getAccountNumber()));
    }

    @Test
    void depositUpdatesBalanceAndCommitsTransaction() throws Exception {
        Customer owner = new Customer(1, "Sara", "01022223333");
        SavingsAccount acc = new SavingsAccount("ACC100", new BigDecimal("200.00"), owner);
        when(accountDAO.findByAccountNumberForUpdate(connection, "ACC100")).thenReturn(Optional.of(acc));

        Account updated = bankService.deposit("ACC100", new BigDecimal("150.50"), "sara");

        assertEquals(new BigDecimal("350.50"), updated.getBalance());
        verify(accountDAO).updateBalance(connection, "ACC100", new BigDecimal("350.50"));
        verify(transactionDAO).insert(eq(connection), argThat(tx ->
                tx.getType() == TransactionType.DEPOSIT
                        && tx.getAmount().equals(new BigDecimal("150.50"))));
        verify(connection).commit();
        verify(fraudDetectionService).evaluate(eq("sara"), eq("ACC100"), eq(new BigDecimal("150.50")), anyList(), any());
    }

    @Test
    void depositRejectsZeroOrNegativeAmount() {
        assertThrows(InvalidAmountException.class, () -> bankService.deposit("ACC100", BigDecimal.ZERO));
        assertThrows(InvalidAmountException.class, () -> bankService.deposit("ACC100", new BigDecimal("-10")));
        verifyNoInteractions(accountDAO);
    }

    @Test
    void withdrawEnforcesDailyLimitAndInsufficientFunds() throws Exception {
        Customer owner = new Customer(1, "Omar", "01033334444");
        SavingsAccount acc = new SavingsAccount("ACC200", new BigDecimal("10000.00"), owner);
        when(accountDAO.findByAccountNumberForUpdate(connection, "ACC200")).thenReturn(Optional.of(acc));
        when(transactionDAO.sumDailyOutflow(eq(connection), eq("ACC200"), any(), any()))
                .thenReturn(new BigDecimal("4500.00"));

        assertThrows(DailyLimitExceededException.class,
                () -> bankService.withdraw("ACC200", new BigDecimal("600.00"), "omar"));
        verify(connection).rollback();

        // Insufficient funds test
        SavingsAccount lowAcc = new SavingsAccount("ACC201", new BigDecimal("50.00"), owner);
        when(accountDAO.findByAccountNumberForUpdate(connection, "ACC201")).thenReturn(Optional.of(lowAcc));
        when(transactionDAO.sumDailyOutflow(eq(connection), eq("ACC201"), any(), any()))
                .thenReturn(BigDecimal.ZERO);

        assertThrows(InsufficientFundsException.class,
                () -> bankService.withdraw("ACC201", new BigDecimal("100.00"), "omar"));
        verify(connection, times(2)).rollback();
    }

    @Test
    void transferCommitsBothSidesAtomicallyAndRejectsSameAccount() throws Exception {
        assertThrows(InvalidAmountException.class,
                () -> bankService.transfer("ACC1", "ACC1", new BigDecimal("10.00"), "user"));

        Customer owner = new Customer(1, "Mona", "01044445555");
        SavingsAccount from = new SavingsAccount("ACC1", new BigDecimal("1000.00"), owner);
        CheckingAccount to = new CheckingAccount("ACC2", new BigDecimal("100.00"), owner);

        when(accountDAO.findByAccountNumberForUpdate(connection, "ACC1")).thenReturn(Optional.of(from));
        when(accountDAO.findByAccountNumberForUpdate(connection, "ACC2")).thenReturn(Optional.of(to));
        when(transactionDAO.sumDailyOutflow(eq(connection), eq("ACC1"), any(), any()))
                .thenReturn(BigDecimal.ZERO);

        bankService.transfer("ACC1", "ACC2", new BigDecimal("250.00"), "mona");

        assertEquals(new BigDecimal("750.00"), bankService.getBalance("ACC1"));
        assertEquals(new BigDecimal("350.00"), bankService.getBalance("ACC2"));
        verify(transactionDAO, times(2)).insert(eq(connection), any(Transaction.class));
        verify(connection).commit();
    }

    @Test
    void transferRollsBackWhenSecondAccountMissing() throws Exception {
        Customer owner = new Customer(1, "Mona", "01044445555");
        SavingsAccount from = new SavingsAccount("ACC1", new BigDecimal("1000.00"), owner);

        when(accountDAO.findByAccountNumberForUpdate(connection, "ACC1")).thenReturn(Optional.of(from));
        when(accountDAO.findByAccountNumberForUpdate(connection, "ACC2")).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class,
                () -> bankService.transfer("ACC1", "ACC2", new BigDecimal("100.00"), "mona"));
        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    @Test
    void transferRollsBackOnSqlFailureDuringCredit() throws Exception {
        Customer owner = new Customer(1, "Mona", "01044445555");
        SavingsAccount from = new SavingsAccount("ACC1", new BigDecimal("1000.00"), owner);
        SavingsAccount to = new SavingsAccount("ACC2", new BigDecimal("200.00"), owner);

        when(accountDAO.findByAccountNumberForUpdate(connection, "ACC1")).thenReturn(Optional.of(from));
        when(accountDAO.findByAccountNumberForUpdate(connection, "ACC2")).thenReturn(Optional.of(to));
        when(transactionDAO.sumDailyOutflow(eq(connection), eq("ACC1"), any(), any()))
                .thenReturn(BigDecimal.ZERO);
        doThrow(new SQLException("Simulated DB failure")).when(accountDAO)
                .updateBalance(connection, "ACC2", new BigDecimal("300.00"));

        assertThrows(Exception.class,
                () -> bankService.transfer("ACC1", "ACC2", new BigDecimal("100.00"), "mona"));
        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    @Test
    void historyFilteringAndMonthlyInterestWork() throws Exception {
        Customer owner = new Customer(1, "Nour", "01055556666");
        SavingsAccount savings = new SavingsAccount("ACC9", new BigDecimal("1200.00"), owner);
        when(accountDAO.findByAccountNumber("ACC9")).thenReturn(Optional.of(savings));

        LocalDateTime now = LocalDateTime.now();
        List<Transaction> txs = List.of(
                new Transaction(1, TransactionType.DEPOSIT, new BigDecimal("500.00"), now.minusDays(2), "ACC9"),
                new Transaction(2, TransactionType.WITHDRAW, new BigDecimal("100.00"), now.minusDays(1), "ACC9"),
                new Transaction(3, TransactionType.DEPOSIT, new BigDecimal("50.00"), now, "ACC9")
        );
        when(transactionDAO.findByAccountNumber("ACC9")).thenReturn(txs);

        List<Transaction> filtered = bankService.getHistory(
                "ACC9", now.minusDays(3), now, TransactionType.DEPOSIT,
                new BigDecimal("100.00"), new BigDecimal("600.00"));
        assertEquals(1, filtered.size());
        assertEquals(1, filtered.get(0).getId());

        when(accountDAO.findAll()).thenReturn(List.of(savings));
        Map<String, BigDecimal> adjustments = bankService.applyMonthlyInterestAndFees("admin");
        assertEquals(new BigDecimal("3.00"), adjustments.get("ACC9"));
        assertEquals(new BigDecimal("1203.00"), savings.getBalance());
        verify(connection).commit();
    }

    @Test
    void concurrentDepositsAndWithdrawalsProduceExactFinalBalance() throws Exception {
        Customer owner = new Customer(1, "ConcurrentUser", "01066667777");
        AtomicReference<BigDecimal> dbBalance = new AtomicReference<>(new BigDecimal("1000.00"));

        when(dbConnection.getConnection()).thenAnswer(inv -> {
            Connection c = mock(Connection.class);
            when(c.getAutoCommit()).thenReturn(true);
            return c;
        });

        when(accountDAO.findByAccountNumberForUpdate(any(Connection.class), eq("ACC_CONC")))
                .thenAnswer(inv -> Optional.of(new SavingsAccount("ACC_CONC", dbBalance.get(), owner)));

        when(accountDAO.updateBalance(any(Connection.class), eq("ACC_CONC"), any(BigDecimal.class)))
                .thenAnswer(inv -> {
                    dbBalance.set(inv.getArgument(2));
                    return true;
                });

        when(transactionDAO.sumDailyOutflow(any(Connection.class), eq("ACC_CONC"), any(), any()))
                .thenReturn(BigDecimal.ZERO);

        int threads = 10;
        int opsPerThread = 20;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        for (int t = 0; t < threads; t++) {
            final boolean isDeposit = (t % 2 == 0);
            futures.add(pool.submit(() -> {
                startGate.await();
                for (int i = 0; i < opsPerThread; i++) {
                    if (isDeposit) {
                        bankService.deposit("ACC_CONC", new BigDecimal("10.00"), "tester");
                    } else {
                        bankService.withdraw("ACC_CONC", new BigDecimal("5.00"), "tester");
                    }
                }
                return null;
            }));
        }

        startGate.countDown();
        for (Future<?> future : futures) {
            future.get();
        }
        pool.shutdown();

        // 5 deposit threads * 20 * 10 = +1000; 5 withdraw threads * 20 * 5 = -500 => 1000 + 1000 - 500 = 1500.00
        assertEquals(new BigDecimal("1500.00"), dbBalance.get());
        assertEquals(new BigDecimal("1500.00"), bankService.getBalance("ACC_CONC"));
    }

    @Test
    void loadCacheAndLookupMethodsWork() throws Exception {
        Customer owner = new Customer(5, "Ziad", "0107777");
        SavingsAccount acc = new SavingsAccount("ACC_Z", new BigDecimal("400.00"), owner);
        Transaction tx = new Transaction(1, TransactionType.DEPOSIT, new BigDecimal("400.00"),
                LocalDateTime.now(), "ACC_Z");

        when(accountDAO.findAll()).thenReturn(List.of(acc));
        when(transactionDAO.findAll()).thenReturn(List.of(tx));
        when(accountDAO.findByCustomerId(5)).thenReturn(List.of(acc));
        when(customerDAO.findById(5)).thenReturn(Optional.of(owner));

        bankService.loadCache();
        assertEquals(1, bankService.getAllAccounts().size());
        assertEquals(1, bankService.getAccountsByCustomerId(5).size());
        assertEquals(1, bankService.getAllTransactions().size());
        assertEquals(1, bankService.getTransactionLogSnapshot().size());
        assertEquals("Ziad", bankService.getCustomerById(5).getName());
    }

    @Test
    void adminCreatesAccountForExistingCustomerUserAndValidatesOwner() throws Exception {
        Customer targetCustomer = new Customer(25, "Laila", "01088889999");
        User targetUser = new User(12, "laila", "hash", Role.CUSTOMER, 0, false, 25);

        when(userDAO.findByUsername("laila")).thenReturn(Optional.of(targetUser));
        when(customerDAO.findById(25)).thenReturn(Optional.of(targetCustomer));

        Account created = bankService.createAccount(
                null, AccountType.CHECKING, new BigDecimal("300.00"),
                "admin", Role.ADMIN, "laila");

        assertEquals(25, created.getOwner().getId());
        assertEquals("Laila", created.getOwner().getName());
        verify(customerDAO, never()).insert(any(), any());
        verify(accountDAO).insert(eq(connection), argThat(a -> a.getOwner().getId() == 25));

        // Unknown username -> AccountNotFoundException
        when(userDAO.findByUsername("ghost")).thenReturn(Optional.empty());
        assertThrows(AccountNotFoundException.class, () -> bankService.createAccount(
                null, AccountType.SAVINGS, BigDecimal.TEN, "admin", Role.ADMIN, "ghost"));

        // Target user without customer profile (e.g. another ADMIN) -> BankException
        User adminTarget = new User(1, "admin2", "hash", Role.ADMIN, 0, false, null);
        when(userDAO.findByUsername("admin2")).thenReturn(Optional.of(adminTarget));
        assertThrows(BankException.class, () -> bankService.createAccount(
                null, AccountType.SAVINGS, BigDecimal.TEN, "admin", Role.ADMIN, "admin2"));

        // Customer requester cannot override ownerUsername
        Customer selfCustomer = new Customer(99, "Self", "0101111");
        Account selfCreated = bankService.createAccount(
                selfCustomer, AccountType.SAVINGS, BigDecimal.ZERO,
                "self_user", Role.CUSTOMER, "laila");
        assertEquals(99, selfCreated.getOwner().getId());
        verify(userDAO, never()).findByUsername("self_user");
    }
}
