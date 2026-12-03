package com.bank.service;

import com.bank.dao.ClaimCodeDAO;
import com.bank.dao.CustomerDAO;
import com.bank.dao.DBConnection;
import com.bank.dao.UserDAO;
import com.bank.exception.AccountLockedException;
import com.bank.exception.AuthenticationException;
import com.bank.exception.BankException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.Role;
import com.bank.model.User;
import com.bank.security.PasswordUtil;
import com.bank.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles user registration, BCrypt authentication, 3-attempt account lockout,
 * admin user unlocking, and in-memory bearer token sessions.
 */
public class AuthService {

    /** Maximum consecutive failed login attempts before locking the account. */
    public static final int MAX_FAILED_ATTEMPTS = 3;
    /** Session token lifetime in minutes. */
    public static final long SESSION_TTL_MINUTES = 60L;
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final Duration CLAIM_CODE_TTL = Duration.ofDays(7);
    private static final String INVALID_CLAIM_CODE_MESSAGE =
            "Claim code is invalid, expired, already used, or no longer eligible";
    private static final String INELIGIBLE_ACCOUNT_MESSAGE = "Account is not eligible for a claim code";
    private static final SecureRandom CLAIM_CODE_RANDOM = new SecureRandom();

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthService.class);

    private final DBConnection dbConnection;
    private final UserDAO userDAO;
    private final CustomerDAO customerDAO;
    private final ClaimCodeDAO claimCodeDAO;
    private final AuditService auditService;
    private final Map<String, SessionEntry> activeSessions = new ConcurrentHashMap<>();

    /**
     * Constructs an AuthService with its required dependencies.
     *
     * @param dbConnection JDBC connection manager
     * @param userDAO      user DAO
     * @param customerDAO  customer DAO
     * @param auditService audit logging service
     */
    public AuthService(DBConnection dbConnection,
                       UserDAO userDAO,
                       CustomerDAO customerDAO,
                       AuditService auditService) {
        this(dbConnection, userDAO, customerDAO, new ClaimCodeDAO(), auditService);
    }

    /**
     * Constructs an AuthService with the claim-code DAO explicitly supplied.
     *
     * @param dbConnection JDBC connection manager
     * @param userDAO      user DAO
     * @param customerDAO  customer DAO
     * @param claimCodeDAO one-time claim-code DAO
     * @param auditService audit logging service
     */
    public AuthService(DBConnection dbConnection,
                       UserDAO userDAO,
                       CustomerDAO customerDAO,
                       ClaimCodeDAO claimCodeDAO,
                       AuditService auditService) {
        this.dbConnection = Objects.requireNonNull(dbConnection, "dbConnection must not be null");
        this.userDAO = Objects.requireNonNull(userDAO, "userDAO must not be null");
        this.customerDAO = Objects.requireNonNull(customerDAO, "customerDAO must not be null");
        this.claimCodeDAO = Objects.requireNonNull(claimCodeDAO, "claimCodeDAO must not be null");
        this.auditService = auditService;
    }

    /**
     * Registers a new customer user account with BCrypt-hashed credentials.
     *
     * @param username      unique username
     * @param plainPassword plain-text password (at least 6 characters)
     * @param fullName      customer full name
     * @param phone         customer phone number
     * @return newly created {@link User}
     * @throws BankException if username already exists or validation/DB fails
     */
    public User registerCustomer(String username,
                                 String plainPassword,
                                 String fullName,
                                 String phone) throws BankException {
        return register(username, plainPassword, Role.CUSTOMER, fullName, phone);
    }

    /**
     * Registers a CUSTOMER user linked to the customer who owns an existing account.
     * The claim code is hashed before lookup and redeemed in the same transaction as the user insert.
     *
     * @param username      unique username
     * @param plainPassword plain-text password
     * @param fullName      submitted full name (not used to overwrite existing customer data)
     * @param phone         submitted phone (not used to overwrite existing customer data)
     * @param claimCode     one-time bank-issued claim code
     * @return newly persisted {@link User}
     * @throws BankException if the code is invalid/ineligible, the username exists, or persistence fails
     */
    public User registerCustomerWithClaim(String username,
                                          String plainPassword,
                                          String fullName,
                                          String phone,
                                          String claimCode) throws BankException {
        String cleanUsername = ValidationUtil.requireNonBlank(username, "Username");
        if (plainPassword == null || plainPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new AuthenticationException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters long");
        }
        ValidationUtil.requireNonBlank(fullName, "Customer name");
        ValidationUtil.requireNonBlank(phone, "Customer phone");
        if (claimCode == null || claimCode.isBlank()) {
            throw new BankException(INVALID_CLAIM_CODE_MESSAGE);
        }
        String codeHash = hashClaimCode(claimCode.trim());

        try (Connection conn = dbConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                if (userDAO.findByUsername(conn, cleanUsername).isPresent()) {
                    throw new AuthenticationException("Username already exists: " + cleanUsername);
                }

                LocalDateTime now = LocalDateTime.now();
                ClaimCodeDAO.StoredClaim storedClaim = claimCodeDAO.findByHashForUpdate(conn, codeHash)
                        .orElseThrow(() -> new BankException(INVALID_CLAIM_CODE_MESSAGE));
                if (storedClaim.claimedAt() != null || storedClaim.expiresAt() == null
                        || !storedClaim.expiresAt().isAfter(now)) {
                    throw new BankException(INVALID_CLAIM_CODE_MESSAGE);
                }

                ClaimCodeDAO.AccountClaim account = claimCodeDAO
                        .findAccountForUpdate(conn, storedClaim.accountNumber())
                        .orElseThrow(() -> new BankException(INVALID_CLAIM_CODE_MESSAGE));
                if (account.customerId() != storedClaim.customerId()) {
                    throw new BankException(INVALID_CLAIM_CODE_MESSAGE);
                }

                Customer customer = claimCodeDAO.lockCustomer(conn, storedClaim.customerId())
                        .orElseThrow(() -> new BankException(INVALID_CLAIM_CODE_MESSAGE));
                if (userDAO.hasCustomerUser(conn, customer.getId())) {
                    throw new BankException(INVALID_CLAIM_CODE_MESSAGE);
                }
                if (!claimCodeDAO.redeem(conn, codeHash, now)) {
                    throw new BankException(INVALID_CLAIM_CODE_MESSAGE);
                }

                User user = new User(
                        0,
                        cleanUsername,
                        PasswordUtil.hash(plainPassword),
                        Role.CUSTOMER,
                        0,
                        false,
                        customer.getId());
                userDAO.insert(conn, user);
                conn.commit();

                audit(cleanUsername, "REGISTER", "Registered user with role " + Role.CUSTOMER,
                        AuditService.FLAG_NORMAL);
                return user;
            } catch (Exception ex) {
                rollbackQuietly(conn);
                if (ex instanceof BankException bankEx) {
                    throw bankEx;
                }
                throw new BankException("Registration failed: " + ex.getMessage(), ex);
            } finally {
                restoreAutoCommit(conn, originalAutoCommit);
            }
        } catch (SQLException ex) {
            throw new BankException("Database error during registration", ex);
        }
    }

    private String hashClaimCode(String code) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(code.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }

    /**
     * Issues a seven-day, one-time code for an existing account that has no linked user.
     * The plaintext code is returned once and only its SHA-256 digest is stored.
     *
     * @param accountNumber existing account number
     * @return one-time code and expiration time
     * @throws BankException if the account is missing/ineligible or persistence fails
     */
    public IssuedClaimCode issueClaimCode(String accountNumber) throws BankException {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new BankException(INELIGIBLE_ACCOUNT_MESSAGE);
        }
        String cleanAccountNumber = accountNumber.trim();

        try (Connection conn = dbConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                ClaimCodeDAO.AccountClaim account = claimCodeDAO.findAccountForUpdate(conn, cleanAccountNumber)
                        .orElseThrow(() -> new BankException(INELIGIBLE_ACCOUNT_MESSAGE));
                Customer customer = claimCodeDAO.lockCustomer(conn, account.customerId())
                        .orElseThrow(() -> new BankException(INELIGIBLE_ACCOUNT_MESSAGE));
                if (userDAO.hasCustomerUser(conn, customer.getId())) {
                    throw new BankException(INELIGIBLE_ACCOUNT_MESSAGE);
                }

                LocalDateTime now = LocalDateTime.now();
                claimCodeDAO.invalidateActiveCodes(conn, customer.getId(), now);
                String code = generateClaimCode();
                LocalDateTime expiresAt = now.plus(CLAIM_CODE_TTL);
                claimCodeDAO.insert(conn, hashClaimCode(code), account.accountNumber(), customer.getId(), expiresAt);
                conn.commit();
                return new IssuedClaimCode(code, expiresAt);
            } catch (Exception ex) {
                rollbackQuietly(conn);
                if (ex instanceof BankException bankEx) {
                    throw bankEx;
                }
                throw new BankException("Claim code issuance failed", ex);
            } finally {
                restoreAutoCommit(conn, originalAutoCommit);
            }
        } catch (SQLException ex) {
            throw new BankException("Database error during claim code issuance", ex);
        }
    }

    private String generateClaimCode() {
        byte[] randomBytes = new byte[32];
        CLAIM_CODE_RANDOM.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    /** Plaintext claim code and expiry returned only by the admin issuance endpoint. */
    public record IssuedClaimCode(String code, LocalDateTime expiresAt) {
    }

    /**
     * Registers a new user account with the specified role.
     *
     * @param username      unique username
     * @param plainPassword plain-text password
     * @param role          user role (ADMIN or CUSTOMER)
     * @param fullName      customer name (required for CUSTOMER role)
     * @param phone         customer phone (required for CUSTOMER role)
     * @return newly persisted {@link User}
     * @throws BankException on duplicate username, invalid input, or DB error
     */
    public User register(String username,
                         String plainPassword,
                         Role role,
                         String fullName,
                         String phone) throws BankException {
        String cleanUsername = ValidationUtil.requireNonBlank(username, "Username");
        if (plainPassword == null || plainPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new AuthenticationException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters long");
        }
        Role targetRole = role != null ? role : Role.CUSTOMER;

        try (Connection conn = dbConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                if (userDAO.findByUsername(conn, cleanUsername).isPresent()) {
                    throw new AuthenticationException("Username already exists: " + cleanUsername);
                }

                Integer customerId = null;
                if (targetRole == Role.CUSTOMER) {
                    String cleanName = ValidationUtil.requireNonBlank(fullName, "Customer name");
                    String cleanPhone = ValidationUtil.requireNonBlank(phone, "Customer phone");
                    Customer customer = customerDAO.insert(conn, new Customer(cleanName, cleanPhone));
                    customerId = customer.getId();
                }

                User user = new User(
                        0,
                        cleanUsername,
                        PasswordUtil.hash(plainPassword),
                        targetRole,
                        0,
                        false,
                        customerId);
                userDAO.insert(conn, user);
                conn.commit();

                audit(cleanUsername, "REGISTER", "Registered user with role " + targetRole, AuditService.FLAG_NORMAL);
                return user;
            } catch (Exception ex) {
                rollbackQuietly(conn);
                if (ex instanceof BankException bankEx) {
                    throw bankEx;
                }
                throw new BankException("Registration failed: " + ex.getMessage(), ex);
            } finally {
                restoreAutoCommit(conn, originalAutoCommit);
            }
        } catch (SQLException ex) {
            throw new BankException("Database error during registration", ex);
        }
    }

    /**
     * Authenticates a user by username and password, enforcing 3-attempt lockout.
     *
     * @param username      login username
     * @param plainPassword plain-text password
     * @return authenticated {@link User}
     * @throws AuthenticationException if credentials are invalid
     * @throws AccountLockedException  if account is locked or becomes locked on this attempt
     * @throws BankException           on database error
     */
    public User login(String username, String plainPassword) throws BankException {
        if (username == null || username.isBlank() || plainPassword == null || plainPassword.isBlank()) {
            throw new AuthenticationException("Username and password are required");
        }
        String cleanUsername = username.trim();

        try {
            User user = userDAO.findByUsername(cleanUsername).orElse(null);
            if (user == null) {
                LOGGER.warn("Failed login attempt for unknown username '{}'", cleanUsername);
                audit(cleanUsername, "LOGIN_FAILED", "Unknown username", AuditService.FLAG_FAILED);
                throw new AuthenticationException("Invalid username or password");
            }

            if (user.isLocked()) {
                LOGGER.warn("Login blocked for locked user '{}'", cleanUsername);
                audit(cleanUsername, "LOGIN_LOCKED", "Account is locked", AuditService.FLAG_FAILED);
                throw new AccountLockedException(
                        "Account is locked after repeated failed attempts. Contact an administrator.");
            }

            if (!PasswordUtil.verify(plainPassword, user.getPasswordHash())) {
                int attempts = user.getFailedAttempts() + 1;
                boolean shouldLock = attempts >= MAX_FAILED_ATTEMPTS;
                user.setFailedAttempts(attempts);
                user.setLocked(shouldLock);
                userDAO.updateLoginState(cleanUsername, attempts, shouldLock);

                LOGGER.warn("Failed login attempt {}/{} for user '{}' (locked={})",
                        attempts, MAX_FAILED_ATTEMPTS, cleanUsername, shouldLock);
                audit(cleanUsername, "LOGIN_FAILED",
                        "Failed attempt " + attempts + "/" + MAX_FAILED_ATTEMPTS + (shouldLock ? " [LOCKED]" : ""),
                        AuditService.FLAG_FAILED);

                if (shouldLock) {
                    throw new AccountLockedException(
                            "Account locked after " + MAX_FAILED_ATTEMPTS + " consecutive failed login attempts.");
                }
                throw new AuthenticationException("Invalid username or password");
            }

            if (user.getFailedAttempts() > 0) {
                user.setFailedAttempts(0);
                userDAO.updateLoginState(cleanUsername, 0, false);
            }
            LOGGER.info("User '{}' logged in successfully (role={})", cleanUsername, user.getRole());
            audit(cleanUsername, "LOGIN_SUCCESS", "Authenticated successfully", AuditService.FLAG_NORMAL);
            return user;
        } catch (SQLException ex) {
            throw new BankException("Database error during login", ex);
        }
    }

    /**
     * Unlocks a locked user account and resets its failed attempt counter.
     *
     * @param targetUsername username to unlock
     * @param adminUsername  admin performing the unlock
     * @throws BankException if user does not exist or DB error occurs
     */
    public void unlockUser(String targetUsername, String adminUsername) throws BankException {
        String cleanTarget = ValidationUtil.requireNonBlank(targetUsername, "Target username");
        try {
            User user = userDAO.findByUsername(cleanTarget)
                    .orElseThrow(() -> new AuthenticationException("User not found: " + cleanTarget));
            user.setFailedAttempts(0);
            user.setLocked(false);
            userDAO.updateLoginState(cleanTarget, 0, false);
            LOGGER.info("Admin '{}' unlocked user '{}'", adminUsername, cleanTarget);
            audit(adminUsername, "UNLOCK_USER", "Unlocked user " + cleanTarget, AuditService.FLAG_NORMAL);
        } catch (SQLException ex) {
            throw new BankException("Database error while unlocking user", ex);
        }
    }

    /**
     * Creates an in-memory bearer session token for an authenticated user.
     *
     * @param user authenticated user
     * @return random UUID bearer token
     */
    public String createSession(User user) {
        String token = UUID.randomUUID().toString();
        activeSessions.put(token, new SessionEntry(user, LocalDateTime.now().plusMinutes(SESSION_TTL_MINUTES)));
        return token;
    }

    /**
     * Validates a bearer session token and returns the associated user if valid and unexpired.
     *
     * @param token bearer token
     * @return optional authenticated user
     */
    public Optional<User> validateSession(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        SessionEntry entry = activeSessions.get(token);
        if (entry == null) {
            return Optional.empty();
        }
        if (LocalDateTime.now().isAfter(entry.expiresAt())) {
            activeSessions.remove(token);
            return Optional.empty();
        }
        return Optional.of(entry.user());
    }

    /**
     * Invalidates an active bearer session token.
     *
     * @param token bearer token
     */
    public void logout(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        SessionEntry removed = activeSessions.remove(token);
        if (removed != null) {
            audit(removed.user().getUsername(), "LOGOUT", "Session terminated", AuditService.FLAG_NORMAL);
        }
    }

    /**
     * Enforces role-based ownership access control on a bank account.
     *
     * @param user    authenticated user
     * @param account target bank account
     * @throws SecurityException if a CUSTOMER attempts to access another customer's account
     */
    public void verifyAccountOwnership(User user, Account account) {
        if (user == null) {
            throw new SecurityException("Authentication required");
        }
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        if (user.getCustomerId() == null || account.getOwner() == null
                || !user.getCustomerId().equals(account.getOwner().getId())) {
            audit(user.getUsername(), "ACCESS_DENIED",
                    "Unauthorized access attempt on account " + account.getAccountNumber(),
                    AuditService.FLAG_FAILED);
            throw new SecurityException("Access denied to account " + account.getAccountNumber());
        }
    }

    private void audit(String username, String action, String details, String flag) {
        if (auditService != null) {
            auditService.log(username, action, details, null, flag);
        }
    }

    private void rollbackQuietly(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ex) {
            LOGGER.error("Rollback failed during registration: {}", ex.getMessage(), ex);
        }
    }

    private void restoreAutoCommit(Connection conn, boolean originalAutoCommit) {
        try {
            conn.setAutoCommit(originalAutoCommit);
        } catch (SQLException ex) {
            LOGGER.error("Failed to restore autoCommit: {}", ex.getMessage(), ex);
        }
    }

    private record SessionEntry(User user, LocalDateTime expiresAt) {
    }
}