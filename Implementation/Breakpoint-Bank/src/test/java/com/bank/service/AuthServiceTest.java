package com.bank.service;

import com.bank.dao.CustomerDAO;
import com.bank.dao.ClaimCodeDAO;
import com.bank.dao.DBConnection;
import com.bank.dao.UserDAO;
import com.bank.exception.AccountLockedException;
import com.bank.exception.AuthenticationException;
import com.bank.exception.BankException;
import com.bank.model.Customer;
import com.bank.model.Role;
import com.bank.model.SavingsAccount;
import com.bank.model.User;
import com.bank.security.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private DBConnection dbConnection;
    @Mock
    private UserDAO userDAO;
    @Mock
    private CustomerDAO customerDAO;
    @Mock
    private ClaimCodeDAO claimCodeDAO;
    @Mock
    private AuditService auditService;
    @Mock
    private Connection connection;

    private AuthService authService;

    @BeforeEach
    void setUp() throws Exception {
        lenient().when(dbConnection.getConnection()).thenReturn(connection);
        lenient().when(connection.getAutoCommit()).thenReturn(true);
        authService = new AuthService(dbConnection, userDAO, customerDAO, claimCodeDAO, auditService);
    }

    @Test
    void registerCustomerHashesPasswordAndCreatesCustomer() throws Exception {
        when(userDAO.findByUsername(connection, "alice")).thenReturn(Optional.empty());
        when(customerDAO.insert(eq(connection), any(Customer.class))).thenAnswer(inv -> {
            Customer c = inv.getArgument(1);
            c.setId(7);
            return c;
        });

        User created = authService.registerCustomer("alice", "Secret@123", "Alice", "01012345678");

        assertEquals("alice", created.getUsername());
        assertEquals(Role.CUSTOMER, created.getRole());
        assertEquals(7, created.getCustomerId());
        assertNotEquals("Secret@123", created.getPasswordHash());
        assertTrue(PasswordUtil.verify("Secret@123", created.getPasswordHash()));
        verify(connection).commit();
    }

    @Test
    void registerCustomerWithClaimLinksExistingCustomerWithoutCreatingDuplicate() throws Exception {
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(1);
        Customer existingCustomer = new Customer(25, "Existing Customer", "555-0100");
        when(userDAO.findByUsername(connection, "new-user")).thenReturn(Optional.empty());
        when(claimCodeDAO.findByHashForUpdate(eq(connection), anyString()))
                .thenReturn(Optional.of(new ClaimCodeDAO.StoredClaim("ACC-CLAIM", 25, expiresAt, null)));
        when(claimCodeDAO.findAccountForUpdate(connection, "ACC-CLAIM"))
                .thenReturn(Optional.of(new ClaimCodeDAO.AccountClaim("ACC-CLAIM", 25)));
        when(claimCodeDAO.lockCustomer(connection, 25)).thenReturn(Optional.of(existingCustomer));
        when(userDAO.hasCustomerUser(connection, 25)).thenReturn(false);
        when(claimCodeDAO.redeem(eq(connection), anyString(), any(LocalDateTime.class))).thenReturn(true);
        when(userDAO.insert(eq(connection), any(User.class))).thenAnswer(invocation -> invocation.getArgument(1));

        User created = authService.registerCustomerWithClaim(
                "new-user", "Secret@123", "Submitted Name", "555-0199", "issued-code");

        assertEquals(Role.CUSTOMER, created.getRole());
        assertEquals(25, created.getCustomerId());
        assertNotEquals("Secret@123", created.getPasswordHash());
        assertTrue(PasswordUtil.verify("Secret@123", created.getPasswordHash()));
        verify(customerDAO, never()).insert(eq(connection), any(Customer.class));
        verify(claimCodeDAO).redeem(eq(connection), argThat(hash -> hash.length() == 64 && !hash.equals("issued-code")),
                any(LocalDateTime.class));
        verify(connection).commit();
    }

    @Test
    void registerCustomerWithClaimRejectsUnknownCodeAndRollsBack() throws Exception {
        when(userDAO.findByUsername(connection, "new-user")).thenReturn(Optional.empty());
        when(claimCodeDAO.findByHashForUpdate(eq(connection), anyString())).thenReturn(Optional.empty());

        BankException exception = assertThrows(BankException.class, () -> authService.registerCustomerWithClaim(
                "new-user", "Secret@123", "New Name", "555-0199", "invalid-code"));

        assertTrue(exception.getMessage().contains("Claim code is invalid"));
        verify(connection).rollback();
        verify(userDAO, never()).insert(eq(connection), any(User.class));
    }

    @Test
    void registerCustomerWithClaimRejectsExpiredAndAlreadyUsedCodes() throws Exception {
        when(userDAO.findByUsername(connection, "expired-user")).thenReturn(Optional.empty());
        when(userDAO.findByUsername(connection, "used-user")).thenReturn(Optional.empty());
        when(claimCodeDAO.findByHashForUpdate(eq(connection), anyString()))
                .thenReturn(Optional.of(new ClaimCodeDAO.StoredClaim(
                                "ACC-CLAIM", 25, LocalDateTime.now().minusMinutes(1), null)),
                        Optional.of(new ClaimCodeDAO.StoredClaim(
                                "ACC-CLAIM", 25, LocalDateTime.now().plusDays(1), LocalDateTime.now())));

        assertThrows(BankException.class, () -> authService.registerCustomerWithClaim(
                "expired-user", "Secret@123", "New Name", "555-0199", "expired-code"));
        assertThrows(BankException.class, () -> authService.registerCustomerWithClaim(
                "used-user", "Secret@123", "New Name", "555-0199", "used-code"));

        verify(claimCodeDAO, never()).redeem(eq(connection), anyString(), any(LocalDateTime.class));
        verify(userDAO, never()).insert(eq(connection), any(User.class));
        verify(connection, times(2)).rollback();
    }

    @Test
    void registerCustomerWithClaimRejectsCustomerAlreadyLinkedToAUser() throws Exception {
        when(userDAO.findByUsername(connection, "another-user")).thenReturn(Optional.empty());
        when(claimCodeDAO.findByHashForUpdate(eq(connection), anyString()))
                .thenReturn(Optional.of(new ClaimCodeDAO.StoredClaim(
                        "ACC-CLAIM", 25, LocalDateTime.now().plusDays(1), null)));
        when(claimCodeDAO.findAccountForUpdate(connection, "ACC-CLAIM"))
                .thenReturn(Optional.of(new ClaimCodeDAO.AccountClaim("ACC-CLAIM", 25)));
        when(claimCodeDAO.lockCustomer(connection, 25))
                .thenReturn(Optional.of(new Customer(25, "Existing Customer", "555-0100")));
        when(userDAO.hasCustomerUser(connection, 25)).thenReturn(true);

        assertThrows(BankException.class, () -> authService.registerCustomerWithClaim(
                "another-user", "Secret@123", "New Name", "555-0199", "issued-code"));

        verify(claimCodeDAO, never()).redeem(eq(connection), anyString(), any(LocalDateTime.class));
        verify(userDAO, never()).insert(eq(connection), any(User.class));
        verify(connection).rollback();
    }

    @Test
    void registerCustomerRejectsDuplicateUsername() throws Exception {
        when(userDAO.findByUsername(connection, "alice"))
                .thenReturn(Optional.of(new User(1, "alice", "hash", Role.CUSTOMER, 0, false, 7)));

        assertThrows(AuthenticationException.class, () -> authService.registerCustomer(
                "alice", "Secret@123", "Alice", "555-0100"));

        verify(customerDAO, never()).insert(eq(connection), any(Customer.class));
        verify(userDAO, never()).insert(eq(connection), any(User.class));
        verify(connection).rollback();
    }

    @Test
    void issueClaimCodePersistsOnlyHashForUnlinkedCustomerAccount() throws Exception {
        when(claimCodeDAO.findAccountForUpdate(connection, "ACC-1"))
                .thenReturn(Optional.of(new ClaimCodeDAO.AccountClaim("ACC-1", 25)));
        when(claimCodeDAO.lockCustomer(connection, 25))
                .thenReturn(Optional.of(new Customer(25, "Existing Customer", "555-0100")));
        when(userDAO.hasCustomerUser(connection, 25)).thenReturn(false);

        AuthService.IssuedClaimCode issued = authService.issueClaimCode(" ACC-1 ");

        assertNotNull(issued.code());
        assertEquals(43, issued.code().length());
        assertTrue(issued.expiresAt().isAfter(LocalDateTime.now().plusDays(6)));
        verify(claimCodeDAO).insert(eq(connection),
                argThat(hash -> hash.length() == 64 && !hash.equals(issued.code())),
                eq("ACC-1"), eq(25), any(LocalDateTime.class));
        verify(connection).commit();
    }

    @Test
    void claimRegistrationRollsBackRedemptionWhenUserInsertFails() throws Exception {
        when(userDAO.findByUsername(connection, "new-user")).thenReturn(Optional.empty());
        when(claimCodeDAO.findByHashForUpdate(eq(connection), anyString()))
                .thenReturn(Optional.of(new ClaimCodeDAO.StoredClaim(
                        "ACC-CLAIM", 25, LocalDateTime.now().plusDays(1), null)));
        when(claimCodeDAO.findAccountForUpdate(connection, "ACC-CLAIM"))
                .thenReturn(Optional.of(new ClaimCodeDAO.AccountClaim("ACC-CLAIM", 25)));
        when(claimCodeDAO.lockCustomer(connection, 25))
                .thenReturn(Optional.of(new Customer(25, "Existing Customer", "555-0100")));
        when(userDAO.hasCustomerUser(connection, 25)).thenReturn(false);
        when(claimCodeDAO.redeem(eq(connection), anyString(), any(LocalDateTime.class))).thenReturn(true);
        when(userDAO.insert(eq(connection), any(User.class))).thenThrow(new java.sql.SQLException("insert failed"));

        assertThrows(BankException.class, () -> authService.registerCustomerWithClaim(
                "new-user", "Secret@123", "Submitted Name", "555-0199", "issued-code"));

        verify(claimCodeDAO).redeem(eq(connection), anyString(), any(LocalDateTime.class));
        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    @Test
    void loginLocksAccountAfterThreeFailedAttemptsAndAdminCanUnlock() throws Exception {
        User user = new User(1, "bob", PasswordUtil.hash("Correct@1"), Role.CUSTOMER, 0, false, 10);
        when(userDAO.findByUsername("bob")).thenReturn(Optional.of(user));

        assertThrows(AuthenticationException.class, () -> authService.login("bob", "wrong1"));
        assertEquals(1, user.getFailedAttempts());
        assertFalse(user.isLocked());

        assertThrows(AuthenticationException.class, () -> authService.login("bob", "wrong2"));
        assertEquals(2, user.getFailedAttempts());
        assertFalse(user.isLocked());

        assertThrows(AccountLockedException.class, () -> authService.login("bob", "wrong3"));
        assertEquals(3, user.getFailedAttempts());
        assertTrue(user.isLocked());

        // Even correct password is blocked while locked
        assertThrows(AccountLockedException.class, () -> authService.login("bob", "Correct@1"));

        // Admin unlocks user
        authService.unlockUser("bob", "admin");
        assertFalse(user.isLocked());
        assertEquals(0, user.getFailedAttempts());

        User loggedIn = authService.login("bob", "Correct@1");
        assertEquals("bob", loggedIn.getUsername());
    }

    @Test
    void sessionLifecycleAndOwnershipVerificationWork() {
        User customerUser = new User(2, "carol", "hash", Role.CUSTOMER, 0, false, 15);
        User adminUser = new User(1, "admin", "hash", Role.ADMIN, 0, false, null);

        String token = authService.createSession(customerUser);
        assertTrue(authService.validateSession(token).isPresent());

        SavingsAccount ownAccount = new SavingsAccount("ACC1", BigDecimal.TEN, new Customer(15, "Carol", "010"));
        SavingsAccount otherAccount = new SavingsAccount("ACC2", BigDecimal.TEN, new Customer(99, "Other", "011"));

        assertDoesNotThrow(() -> authService.verifyAccountOwnership(customerUser, ownAccount));
        assertThrows(SecurityException.class, () -> authService.verifyAccountOwnership(customerUser, otherAccount));
        assertDoesNotThrow(() -> authService.verifyAccountOwnership(adminUser, otherAccount));

        authService.logout(token);
        assertTrue(authService.validateSession(token).isEmpty());
    }
}
