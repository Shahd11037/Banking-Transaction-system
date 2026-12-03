package com.bank.dao;

import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.model.AuditLog;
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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DAOMockTest {

    @Mock
    private DBConnection dbConnection;
    @Mock
    private Connection connection;
    @Mock
    private PreparedStatement stmt;
    @Mock
    private ResultSet rs;
    @Mock
    private ResultSet keys;

    @BeforeEach
    void setUp() throws Exception {
        lenient().when(dbConnection.getConnection()).thenReturn(connection);
        lenient().when(connection.prepareStatement(anyString())).thenReturn(stmt);
        lenient().when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(stmt);
        lenient().when(stmt.executeQuery()).thenReturn(rs);
        lenient().when(stmt.getGeneratedKeys()).thenReturn(keys);
    }

    @Test
    void customerDaoCrudAndMappingWork() throws Exception {
        CustomerDAO dao = new CustomerDAO(dbConnection);
        when(keys.next()).thenReturn(true);
        when(keys.getInt(1)).thenReturn(11);

        Customer inserted = dao.insert(new Customer("Mina", "01011"));
        assertEquals(11, inserted.getId());

        when(stmt.executeUpdate()).thenReturn(1);
        assertTrue(dao.update(inserted));

        when(rs.next()).thenReturn(true, false);
        when(rs.getInt("id")).thenReturn(11);
        when(rs.getString("name")).thenReturn("Mina");
        when(rs.getString("phone")).thenReturn("01011");

        Optional<Customer> found = dao.findById(11);
        assertTrue(found.isPresent());
        assertEquals("Mina", found.get().getName());
    }

    @Test
    void accountDaoQueriesAndLockingWork() throws Exception {
        AccountDAO dao = new AccountDAO(dbConnection);
        Customer owner = new Customer(5, "Kareem", "01055");
        Account account = new SavingsAccount("ACC55", new BigDecimal("800.00"), owner);

        dao.insert(account);
        verify(stmt).executeUpdate();

        when(stmt.executeUpdate()).thenReturn(1);
        assertTrue(dao.updateBalance("ACC55", new BigDecimal("900.00")));

        when(rs.next()).thenReturn(true, false);
        when(rs.getInt("customer_id")).thenReturn(5);
        when(rs.getString("customer_name")).thenReturn("Kareem");
        when(rs.getString("customer_phone")).thenReturn("01055");
        when(rs.getString("type")).thenReturn(AccountType.SAVINGS.name());
        when(rs.getString("account_number")).thenReturn("ACC55");
        when(rs.getBigDecimal("balance")).thenReturn(new BigDecimal("900.00"));
        when(rs.getBigDecimal("overdraft_limit")).thenReturn(BigDecimal.ZERO);
        when(rs.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(LocalDateTime.now()));

        Optional<Account> locked = dao.findByAccountNumberForUpdate(connection, "ACC55");
        assertTrue(locked.isPresent());
        assertEquals(new BigDecimal("900.00"), locked.get().getBalance());
    }

    @Test
    void transactionUserAndAuditDaosWork() throws Exception {
        TransactionDAO txDao = new TransactionDAO(dbConnection);
        when(keys.next()).thenReturn(true);
        when(keys.getInt(1)).thenReturn(99);
        Transaction tx = txDao.insert(new Transaction(0, TransactionType.DEPOSIT,
                new BigDecimal("100.00"), LocalDateTime.now(), "ACC1", null));
        assertEquals(99, tx.getId());

        when(rs.next()).thenReturn(true, false);
        when(rs.getBigDecimal("total")).thenReturn(new BigDecimal("250.00"));
        assertEquals(new BigDecimal("250.00"),
                txDao.sumDailyOutflow(connection, "ACC1", LocalDateTime.now().minusHours(1), LocalDateTime.now()));

        UserDAO userDao = new UserDAO(dbConnection);
        User user = userDao.insert(new User(0, "u1", "hash", Role.CUSTOMER, 0, false, 5));
        assertEquals(99, user.getId());

        when(rs.next()).thenReturn(true, false);
        when(rs.getInt("id")).thenReturn(99);
        when(rs.getString("username")).thenReturn("u1");
        when(rs.getString("password_hash")).thenReturn("hash");
        when(rs.getString("role")).thenReturn("CUSTOMER");
        when(rs.getInt("customer_id")).thenReturn(5);
        when(rs.wasNull()).thenReturn(false);
        when(rs.getInt("failed_attempts")).thenReturn(0);
        when(rs.getBoolean("locked")).thenReturn(false);
        assertTrue(userDao.findByUsername("u1").isPresent());

        AuditLogDAO auditDao = new AuditLogDAO(dbConnection);
        auditDao.insert(new AuditLog(0, "u1", "TEST", "details", "ACC1", "NORMAL", LocalDateTime.now()));
        when(rs.next()).thenReturn(true, false);
        when(rs.getString("action")).thenReturn("TEST");
        when(rs.getString("details")).thenReturn("details");
        when(rs.getString("account_number")).thenReturn("ACC1");
        when(rs.getString("flag")).thenReturn("NORMAL");
        when(rs.getTimestamp("timestamp")).thenReturn(Timestamp.valueOf(LocalDateTime.now()));
        List<AuditLog> logs = auditDao.findAll();
        assertEquals(1, logs.size());

        when(rs.next()).thenReturn(true, false);
        assertEquals(1, auditDao.findByAccountNumber("ACC1").size());
    }

    @Test
    void filteredTransactionsFindAllAndDbConnectionScriptWork() throws Exception {
        TransactionDAO txDao = new TransactionDAO(dbConnection);
        LocalDateTime now = LocalDateTime.now();
        when(rs.next()).thenReturn(true, false);
        when(rs.getInt("id")).thenReturn(7);
        when(rs.getString("type")).thenReturn("TRANSFER");
        when(rs.getBigDecimal("amount")).thenReturn(new BigDecimal("120.00"));
        when(rs.getTimestamp("date")).thenReturn(Timestamp.valueOf(now));
        when(rs.getString("account_number")).thenReturn("ACC1");
        when(rs.getString("target_account")).thenReturn("ACC2");

        List<Transaction> filtered = txDao.findFiltered(
                "ACC1", now.minusDays(1), now, TransactionType.TRANSFER,
                new BigDecimal("10.00"), new BigDecimal("500.00"));
        assertEquals(1, filtered.size());

        when(rs.next()).thenReturn(true, false);
        assertEquals(1, txDao.findAll().size());

        when(rs.next()).thenReturn(true, false);
        assertEquals(1, txDao.findByAccountNumber("ACC1").size());

        AccountDAO accountDAO = new AccountDAO(dbConnection);
        when(rs.next()).thenReturn(true, false);
        when(rs.getInt("customer_id")).thenReturn(5);
        when(rs.getString("customer_name")).thenReturn("Kareem");
        when(rs.getString("customer_phone")).thenReturn("01055");
        when(rs.getString("type")).thenReturn("CHECKING");
        when(rs.getString("account_number")).thenReturn("ACC99");
        when(rs.getBigDecimal("balance")).thenReturn(new BigDecimal("300.00"));
        when(rs.getBigDecimal("overdraft_limit")).thenReturn(new BigDecimal("1000.00"));
        when(rs.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(now));
        assertEquals(1, accountDAO.findAll().size());

        when(rs.next()).thenReturn(true, false);
        assertEquals(1, accountDAO.findByCustomerId(5).size());

        UserDAO userDAO = new UserDAO(dbConnection);
        when(stmt.executeUpdate()).thenReturn(1);
        assertTrue(userDAO.updateLoginState("u1", 2, false));

        when(rs.next()).thenReturn(true, false);
        when(rs.getInt("id")).thenReturn(1);
        when(rs.getString("username")).thenReturn("admin");
        when(rs.getString("password_hash")).thenReturn("hash");
        when(rs.getString("role")).thenReturn("ADMIN");
        when(rs.getInt("customer_id")).thenReturn(0);
        when(rs.wasNull()).thenReturn(true);
        when(rs.getInt("failed_attempts")).thenReturn(0);
        when(rs.getBoolean("locked")).thenReturn(false);
        assertEquals(1, userDAO.findAll().size());

        // DBConnection schema script execution & config property fallback
        Statement rawStmt = mock(Statement.class);
        when(connection.createStatement()).thenReturn(rawStmt);
        DBConnection testConn = new DBConnection("jdbc:sqlserver://localhost:1433", "sa", "pass");
        testConn.runSchemaScript(connection);
        verify(rawStmt, atLeast(5)).execute(anyString());
        assertEquals("5000.00", testConn.getConfigValue("bank.daily.limit", "BANK_DAILY_LIMIT", "5000.00"));
    }
}
