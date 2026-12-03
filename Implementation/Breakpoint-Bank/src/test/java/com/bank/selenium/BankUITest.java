package com.bank.selenium;

import com.bank.dao.AccountDAO;
import com.bank.dao.AuditLogDAO;
import com.bank.dao.CustomerDAO;
import com.bank.dao.DBConnection;
import com.bank.dao.TransactionDAO;
import com.bank.dao.UserDAO;
import com.bank.model.Account;
import com.bank.model.AuditLog;
import com.bank.model.Customer;
import com.bank.model.Role;
import com.bank.model.SavingsAccount;
import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.security.PasswordUtil;
import com.bank.selenium.pages.DashboardPage;
import com.bank.selenium.pages.LoginPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * End-to-end Selenium WebDriver tests using headless Chrome and the Page Object Model.
 * Executed under the {@code -Pselenium} Maven profile.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BankUITest {

    @LocalServerPort
    private int port;

    @MockBean
    private DBConnection dbConnection;
    @MockBean
    private CustomerDAO customerDAO;
    @MockBean
    private AccountDAO accountDAO;
    @MockBean
    private TransactionDAO transactionDAO;
    @MockBean
    private UserDAO userDAO;
    @MockBean
    private AuditLogDAO auditLogDAO;

    private WebDriver driver;
    private Map<String, Account> accountsStore;
    private List<Transaction> txStore;
    private Map<String, User> usersStore;
    private AtomicInteger idSeq;

    @BeforeEach
    void setUp() throws Exception {
        accountsStore = new ConcurrentHashMap<>();
        txStore = new CopyOnWriteArrayList<>();
        usersStore = new ConcurrentHashMap<>();
        idSeq = new AtomicInteger(1);

        Customer customer = new Customer(1, "Alice UI", "01012345678");
        User alice = new User(1, "alice", PasswordUtil.hash("Secret@123"), Role.CUSTOMER, 0, false, 1);
        User admin = new User(2, "admin", PasswordUtil.hash("Admin@123"), Role.ADMIN, 0, false, null);
        usersStore.put("alice", alice);
        usersStore.put("admin", admin);

        SavingsAccount primary = new SavingsAccount("ACC-UI-1", new BigDecimal("1000.00"), customer);
        SavingsAccount secondary = new SavingsAccount("ACC-UI-2", new BigDecimal("200.00"), customer);
        accountsStore.put(primary.getAccountNumber(), primary);
        accountsStore.put(secondary.getAccountNumber(), secondary);

        Connection mockConn = mock(Connection.class);
        when(mockConn.getAutoCommit()).thenReturn(true);
        when(dbConnection.getConnection()).thenReturn(mockConn);

        when(userDAO.findByUsername(anyString())).thenAnswer(inv -> Optional.ofNullable(usersStore.get(inv.getArgument(0))));
        when(userDAO.updateLoginState(anyString(), anyInt(), anyBoolean())).thenAnswer(inv -> {
            User u = usersStore.get(inv.getArgument(0));
            if (u != null) {
                u.setFailedAttempts(inv.getArgument(1));
                u.setLocked(inv.getArgument(2));
            }
            return true;
        });

        when(customerDAO.findById(1)).thenReturn(Optional.of(customer));
        doAnswer(inv -> {
            Account acc = inv.getArgument(1);
            accountsStore.put(acc.getAccountNumber(), acc);
            return null;
        }).when(accountDAO).insert(any(Connection.class), any(Account.class));
        when(accountDAO.findAll()).thenAnswer(inv -> new ArrayList<>(accountsStore.values()));
        when(accountDAO.findByCustomerId(1)).thenAnswer(inv -> new ArrayList<>(accountsStore.values()));
        when(accountDAO.findByAccountNumber(anyString()))
                .thenAnswer(inv -> Optional.ofNullable(accountsStore.get(inv.getArgument(0))));
        when(accountDAO.findByAccountNumberForUpdate(any(Connection.class), anyString()))
                .thenAnswer(inv -> Optional.ofNullable(accountsStore.get(inv.getArgument(1))));
        when(accountDAO.updateBalance(any(Connection.class), anyString(), any(BigDecimal.class)))
                .thenAnswer(inv -> {
                    String num = inv.getArgument(1);
                    BigDecimal bal = inv.getArgument(2);
                    Account existing = accountsStore.get(num);
                    if (existing != null) {
                        accountsStore.put(num, new SavingsAccount(num, bal, existing.getOwner()));
                    }
                    return true;
                });

        when(transactionDAO.findAll()).thenAnswer(inv -> new ArrayList<>(txStore));
        when(transactionDAO.findByAccountNumber(anyString())).thenAnswer(inv -> {
            String num = inv.getArgument(0);
            return txStore.stream()
                    .filter(t -> num.equals(t.getAccountNumber()))
                    .sorted(Comparator.comparingInt(Transaction::getId).reversed())
                    .toList();
        });
        when(transactionDAO.insert(any(Connection.class), any(Transaction.class))).thenAnswer(inv -> {
            Transaction tx = inv.getArgument(1);
            tx.setId(idSeq.getAndIncrement());
            txStore.add(tx);
            return tx;
        });
        when(transactionDAO.sumDailyOutflow(any(Connection.class), anyString(), any(), any()))
                .thenReturn(BigDecimal.ZERO);
        doNothing().when(auditLogDAO).insert(any(AuditLog.class));

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1440,900");
        driver = new ChromeDriver(options);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void fullWebUserJourneyLoginDepositWithdrawInsufficientFundsAndTransfer() {
        String baseUrl = "http://localhost:" + port;
        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dashboard = new DashboardPage(driver);

        // 1. Login failure shows error message
        loginPage.open(baseUrl);
        loginPage.login("alice", "wrongpass");
        assertTrue(loginPage.getErrorMessage().contains("Invalid username or password"));

        // 2. Login success navigates to dashboard (customer does NOT see #owner-username)
        loginPage.login("alice", "Secret@123");
        dashboard.waitUntilLoaded();
        assertFalse(dashboard.isOwnerUsernameVisible());
        dashboard.selectAccount("ACC-UI-1");
        dashboard.waitForBalance("1000.00");

        // 3. Deposit updates balance & history table
        dashboard.deposit("250.00");
        dashboard.waitForBalance("1250.00");
        assertTrue(dashboard.getHistoryText().contains("DEPOSIT"));
        assertTrue(dashboard.getHistoryText().contains("250.00"));

        // 4. Withdraw updates balance
        dashboard.withdraw("150.00");
        dashboard.waitForBalance("1100.00");
        assertTrue(dashboard.getHistoryText().contains("WITHDRAW"));

        // 5. Insufficient funds displays error message
        dashboard.withdraw("5000.00");
        assertTrue(dashboard.getErrorMessage().contains("Insufficient funds"));

        // 6. Transfer updates balance & history table
        dashboard.transfer("ACC-UI-2", "100.00");
        dashboard.waitForBalance("1000.00");
        assertTrue(dashboard.getHistoryText().contains("TRANSFER"));
        assertTrue(dashboard.getHistoryText().contains("ACC-UI-2"));
        assertTrue(dashboard.getHistoryRowCount() >= 3);

        // 7. Verify destination account balance increased
        dashboard.selectAccount("ACC-UI-2");
        dashboard.waitForBalance("300.00");

        // 8. Logout and login as ADMIN -> #owner-username is visible and links account to alice
        dashboard.logout();
        loginPage.login("admin", "Admin@123");
        dashboard.waitUntilLoaded();
        assertTrue(dashboard.isOwnerUsernameVisible());
        dashboard.createAccount("CHECKING", "450.00", "alice");
        dashboard.waitForBalance("450.00");
        assertTrue(accountsStore.values().stream()
                .anyMatch(a -> a.getBalance().equals(new BigDecimal("450.00"))
                        && a.getOwner().getId() == 1));
    }
}
