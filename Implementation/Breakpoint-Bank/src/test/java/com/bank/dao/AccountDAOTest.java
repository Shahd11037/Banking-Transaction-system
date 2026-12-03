package com.bank.dao;

import com.bank.factory.AccountFactory;
import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.model.AuditLog;
import com.bank.model.Customer;
import com.bank.model.Role;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import com.bank.model.User;
import com.bank.security.PasswordUtil;
import com.bank.service.AuditService;
import com.bank.service.BankService;
import com.bank.service.FraudDetectionService;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests against the isolated SQL Server {@code BankDB_Test} database.
 * Automatically creates {@code BankDB_Test} and schema if missing, and cleans data between tests.
 */
class AccountDAOTest {

    private static final String TEST_DB_NAME = "BankDB_Test";

    private static DBConnection testDb;
    private static boolean dbAvailable;

    private CustomerDAO customerDAO;
    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;
    private UserDAO userDAO;
    private AuditLogDAO auditLogDAO;

    @BeforeAll
    static void initTestDatabase() {
        String host = envOrDefault("TEST_DB_HOST", "localhost");
        String port = envOrDefault("TEST_DB_PORT", "1433");
        String user = envOrDefault("DB_USERNAME", "sa");
        String password = envOrDefault("DB_PASSWORD", "YourStrong@Passw0rd");
        boolean requireSqlServer = Boolean.parseBoolean(System.getenv("REQUIRE_SQLSERVER"));

        String masterUrl = String.format(
                "jdbc:sqlserver://%s:%s;databaseName=master;encrypt=true;trustServerCertificate=true;loginTimeout=2",
                host, port);
        String testUrl = String.format(
                "jdbc:sqlserver://%s:%s;databaseName=%s;encrypt=true;trustServerCertificate=true;loginTimeout=5",
                host, port, TEST_DB_NAME);

        try (Connection masterConn = DriverManager.getConnection(masterUrl, user, password);
             Statement stmt = masterConn.createStatement()) {
            stmt.execute("IF DB_ID('" + TEST_DB_NAME + "') IS NULL CREATE DATABASE " + TEST_DB_NAME);
            testDb = new DBConnection(testUrl, user, password);
            try (Connection initConn = testDb.getConnection()) {
                assertNotNull(initConn);
            }
            dbAvailable = true;
        } catch (SQLException ex) {
            dbAvailable = false;
            if (requireSqlServer) {
                fail("SQL Server is required in this environment but BankDB_Test could not be initialized: "
                        + ex.getMessage());
            }
        }
    }

    @BeforeEach
    void cleanTables() throws SQLException {
        Assumptions.assumeTrue(dbAvailable,
                "Skipping SQL Server integration tests: BankDB_Test is not reachable over TCP/IP");
        customerDAO = new CustomerDAO(testDb);
        accountDAO = new AccountDAO(testDb);
        transactionDAO = new TransactionDAO(testDb);
        userDAO = new UserDAO(testDb);
        auditLogDAO = new AuditLogDAO(testDb);

        try (Connection conn = testDb.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM dbo.transactions");
            stmt.execute("DELETE FROM dbo.audit_log");
            stmt.execute("DELETE FROM dbo.users WHERE username <> 'admin'");
            stmt.execute("DELETE FROM dbo.accounts");
            stmt.execute("DELETE FROM dbo.customers");
        }
    }

    @Test
    void customerAccountTransactionUserAndAuditCrudWork() throws SQLException {
        Customer customer = customerDAO.insert(new Customer("Test Customer", "01099998888"));
        assertTrue(customer.getId() > 0);
        assertEquals(1, customerDAO.findAll().size());

        Account account = AccountFactory.createAccount(
                AccountType.SAVINGS, "TESTACC001", customer, new BigDecimal("500.00"));
        accountDAO.insert(account);

        Optional<Account> loaded = accountDAO.findByAccountNumber("TESTACC001");
        assertTrue(loaded.isPresent());
        assertEquals(new BigDecimal("500.00"), loaded.get().getBalance());
        assertEquals("Test Customer", loaded.get().getOwner().getName());

        Transaction tx = transactionDAO.insert(new Transaction(
                0, TransactionType.DEPOSIT, new BigDecimal("250.00"),
                LocalDateTime.now(), "TESTACC001", null));
        assertTrue(tx.getId() > 0);
        assertEquals(1, transactionDAO.findByAccountNumber("TESTACC001").size());

        User user = userDAO.insert(new User(
                0, "test_user", PasswordUtil.hash("Pass@123"), Role.CUSTOMER, 0, false, customer.getId()));
        assertTrue(user.getId() > 0);
        assertTrue(userDAO.findByUsername("test_user").isPresent());

        auditLogDAO.insert(new AuditLog(0, "test_user", "LOGIN", "Logged in", null, "NORMAL", LocalDateTime.now()));
        List<AuditLog> logs = auditLogDAO.findAll();
        assertEquals(1, logs.size());
    }

    @Test
    void bankServiceTransferIsAtomicAndRollsBackOnError() throws Exception {
        Customer customer = customerDAO.insert(new Customer("Atomic User", "01012121212"));
        accountDAO.insert(AccountFactory.createAccount(
                AccountType.SAVINGS, "TESTSRC01", customer, new BigDecimal("1000.00")));
        accountDAO.insert(AccountFactory.createAccount(
                AccountType.CHECKING, "TESTDST01", customer, new BigDecimal("200.00")));

        AuditService auditService = new AuditService(auditLogDAO);
        FraudDetectionService fraudService = new FraudDetectionService(auditService);
        BankService service = new BankService(
                testDb, customerDAO, accountDAO, transactionDAO, auditService, fraudService);
        service.loadCache();

        service.transfer("TESTSRC01", "TESTDST01", new BigDecimal("300.00"), "admin");

        assertEquals(new BigDecimal("700.00"),
                accountDAO.findByAccountNumber("TESTSRC01").orElseThrow().getBalance());
        assertEquals(new BigDecimal("500.00"),
                accountDAO.findByAccountNumber("TESTDST01").orElseThrow().getBalance());

        // Attempt transfer beyond balance -> must fail and leave both balances untouched
        assertThrows(Exception.class,
                () -> service.transfer("TESTSRC01", "TESTDST01", new BigDecimal("5000.00"), "admin"));
        assertEquals(new BigDecimal("700.00"),
                accountDAO.findByAccountNumber("TESTSRC01").orElseThrow().getBalance());
        assertEquals(new BigDecimal("500.00"),
                accountDAO.findByAccountNumber("TESTDST01").orElseThrow().getBalance());
    }

    private static String envOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        return (value != null && !value.isBlank()) ? value : fallback;
    }
}
