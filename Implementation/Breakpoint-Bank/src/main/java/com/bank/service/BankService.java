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
import com.bank.factory.AccountFactory;
import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.model.Customer;
import com.bank.model.Role;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import com.bank.model.User;
import com.bank.util.AccountNumberGenerator;
import com.bank.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Core banking business service shared between the Console CLI and Spring Boot REST API.
 * Maintains an in-memory account cache and transaction log synchronized with SQL Server
 * via raw JDBC transactions, per-account {@link ReentrantLock}s, and row-level database locks.
 */
public class BankService {

    /** Default daily withdrawal and outgoing transfer limit per account. */
    public static final BigDecimal DEFAULT_DAILY_LIMIT = new BigDecimal("5000.00");
    private static final int MONEY_SCALE = 2;
    private static final String SYSTEM_USER = "SYSTEM";

    private static final Logger LOGGER = LoggerFactory.getLogger(BankService.class);

    private final DBConnection dbConnection;
    private final CustomerDAO customerDAO;
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final UserDAO userDAO;
    private final AuditService auditService;
    private final FraudDetectionService fraudDetectionService;
    private final BigDecimal dailyLimit;

    /** In-memory account cache keyed by accountNumber, guarded by {@code cacheLock}. */
    private final HashMap<String, Account> accountCache = new HashMap<>();
    /** In-memory transaction log, guarded by {@code cacheLock}. */
    private final ArrayList<Transaction> transactionLog = new ArrayList<>();
    private final Object cacheLock = new Object();
    private final ConcurrentHashMap<String, ReentrantLock> accountLocks = new ConcurrentHashMap<>();

    /**
     * Constructs a BankService with the default daily withdrawal limit (5000.00).
     *
     * @param dbConnection          JDBC connection manager
     * @param customerDAO           customer DAO
     * @param accountDAO            account DAO
     * @param transactionDAO        transaction DAO
     * @param auditService          audit logging service
     * @param fraudDetectionService fraud detection service
     */
    public BankService(DBConnection dbConnection,
                       CustomerDAO customerDAO,
                       AccountDAO accountDAO,
                       TransactionDAO transactionDAO,
                       AuditService auditService,
                       FraudDetectionService fraudDetectionService) {
        this(dbConnection, customerDAO, accountDAO, transactionDAO,
                auditService, fraudDetectionService, DEFAULT_DAILY_LIMIT);
    }

    /**
     * Constructs a BankService with an explicit daily withdrawal limit.
     *
     * @param dbConnection          JDBC connection manager
     * @param customerDAO           customer DAO
     * @param accountDAO            account DAO
     * @param transactionDAO        transaction DAO
     * @param auditService          audit logging service
     * @param fraudDetectionService fraud detection service
     * @param dailyLimit            daily outflow limit per account
     */
    public BankService(DBConnection dbConnection,
                       CustomerDAO customerDAO,
                       AccountDAO accountDAO,
                       TransactionDAO transactionDAO,
                       AuditService auditService,
                       FraudDetectionService fraudDetectionService,
                       BigDecimal dailyLimit) {
        this(dbConnection, customerDAO, accountDAO, transactionDAO,
                new UserDAO(dbConnection), auditService, fraudDetectionService, dailyLimit);
    }

    /**
     * Constructs a BankService with all DAOs including {@link UserDAO} and explicit daily limit.
     *
     * @param dbConnection          JDBC connection manager
     * @param customerDAO           customer DAO
     * @param accountDAO            account DAO
     * @param transactionDAO        transaction DAO
     * @param userDAO               user DAO for resolving owner usernames
     * @param auditService          audit logging service
     * @param fraudDetectionService fraud detection service
     * @param dailyLimit            daily outflow limit per account
     */
    public BankService(DBConnection dbConnection,
                       CustomerDAO customerDAO,
                       AccountDAO accountDAO,
                       TransactionDAO transactionDAO,
                       UserDAO userDAO,
                       AuditService auditService,
                       FraudDetectionService fraudDetectionService,
                       BigDecimal dailyLimit) {
        this.dbConnection = Objects.requireNonNull(dbConnection, "dbConnection must not be null");
        this.customerDAO = Objects.requireNonNull(customerDAO, "customerDAO must not be null");
        this.accountDAO = Objects.requireNonNull(accountDAO, "accountDAO must not be null");
        this.transactionDAO = Objects.requireNonNull(transactionDAO, "transactionDAO must not be null");
        this.userDAO = Objects.requireNonNull(userDAO, "userDAO must not be null");
        this.auditService = auditService;
        this.fraudDetectionService = fraudDetectionService;
        this.dailyLimit = dailyLimit != null
                ? dailyLimit.setScale(MONEY_SCALE, RoundingMode.HALF_UP)
                : DEFAULT_DAILY_LIMIT;
    }

    /**
     * Loads all accounts and transactions from the database into the in-memory collections.
     *
     * @throws BankException if loading from the database fails
     */
    public void loadCache() throws BankException {
        try {
            List<Account> accounts = accountDAO.findAll();
            List<Transaction> transactions = transactionDAO.findAll();
            synchronized (cacheLock) {
                accountCache.clear();
                for (Account account : accounts) {
                    accountCache.put(account.getAccountNumber(), account);
                }
                transactionLog.clear();
                transactionLog.addAll(transactions);
            }
            LOGGER.info("Loaded {} accounts and {} transactions into memory cache",
                    accounts.size(), transactions.size());
        } catch (SQLException ex) {
            LOGGER.error("Failed to load initial cache from database: {}", ex.getMessage(), ex);
            throw new BankException("Failed to initialize banking cache", ex);
        }
    }

    /**
     * Creates a new customer (if not already persisted) and opens a bank account.
     *
     * @param owner          account owner details
     * @param type           SAVINGS or CHECKING
     * @param initialBalance starting balance (>= 0)
     * @return newly created account
     * @throws BankException on validation or database error
     */
    public Account createAccount(Customer owner, AccountType type, BigDecimal initialBalance)
            throws BankException {
        return createAccount(owner, type, initialBalance, SYSTEM_USER);
    }

    /**
     * Opens a bank account on behalf of either the requester or, when requested by an {@link Role#ADMIN},
     * the customer linked to {@code ownerUsername}. Non-admin callers cannot override the owner.
     *
     * @param requesterOwner fallback customer owner for non-admin or new-customer creation
     * @param type           SAVINGS or CHECKING
     * @param initialBalance starting balance (>= 0)
     * @param actorUsername  username performing the action
     * @param actorRole      role of the requester
     * @param ownerUsername  optional existing customer username (honored only for ADMIN)
     * @return newly created account
     * @throws BankException if target user/customer is missing, unlinked, or validation/DB fails
     */
    public Account createAccount(Customer requesterOwner,
                                 AccountType type,
                                 BigDecimal initialBalance,
                                 String actorUsername,
                                 Role actorRole,
                                 String ownerUsername) throws BankException {
        Customer resolvedOwner = requesterOwner;
        if (actorRole == Role.ADMIN && ownerUsername != null && !ownerUsername.isBlank()) {
            String cleanTarget = ownerUsername.trim();
            try {
                User targetUser = userDAO.findByUsername(cleanTarget)
                        .orElseThrow(() -> new AccountNotFoundException("User not found: " + cleanTarget));
                if (targetUser.getCustomerId() == null) {
                    throw new BankException("User '" + cleanTarget + "' does not have a customer profile");
                }
                resolvedOwner = customerDAO.findById(targetUser.getCustomerId())
                        .orElseThrow(() -> new AccountNotFoundException(
                                "Customer profile not found for user: " + cleanTarget));
            } catch (SQLException ex) {
                throw new BankException("Database error resolving owner user '" + cleanTarget + "'", ex);
            }
        }
        return createAccount(resolvedOwner, type, initialBalance, actorUsername);
    }

    /**
     * Creates a new customer (if not already persisted) and opens a bank account,
     * auditing the operation under {@code actorUsername}.
     *
     * @param owner          account owner details
     * @param type           SAVINGS or CHECKING
     * @param initialBalance starting balance (>= 0)
     * @param actorUsername  username performing the action
     * @return newly created account
     * @throws BankException on validation or database error
     */
    public Account createAccount(Customer owner,
                                 AccountType type,
                                 BigDecimal initialBalance,
                                 String actorUsername) throws BankException {
        if (owner == null) {
            throw new BankException("Customer owner must not be null");
        }
        if (type == null) {
            throw new BankException("Account type must not be null");
        }
        ValidationUtil.requireNonBlank(owner.getName(), "Customer name");
        ValidationUtil.requireNonBlank(owner.getPhone(), "Customer phone");
        BigDecimal normalizedInitial = ValidationUtil.requireNonNegativeAmount(initialBalance);

        String accountNumber = generateUniqueAccountNumber();
        Account account = AccountFactory.createAccount(type, accountNumber, owner, normalizedInitial);
        Transaction initialTx = null;

        try (Connection conn = dbConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                if (owner.getId() <= 0) {
                    customerDAO.insert(conn, owner);
                }
                accountDAO.insert(conn, account);
                if (normalizedInitial.compareTo(BigDecimal.ZERO) > 0) {
                    initialTx = new Transaction(0, TransactionType.DEPOSIT, normalizedInitial,
                            LocalDateTime.now(), accountNumber, null);
                    transactionDAO.insert(conn, initialTx);
                }
                conn.commit();
            } catch (Exception ex) {
                rollbackQuietly(conn, ex);
                auditFailure(actorUsername, "CREATE_ACCOUNT", accountNumber, ex.getMessage());
                throw wrapException("Failed to create account", ex);
            } finally {
                restoreAutoCommit(conn, originalAutoCommit);
            }
        } catch (SQLException ex) {
            auditFailure(actorUsername, "CREATE_ACCOUNT", accountNumber, ex.getMessage());
            throw new BankException("Database error while creating account", ex);
        }

        synchronized (cacheLock) {
            accountCache.put(account.getAccountNumber(), account);
            if (initialTx != null) {
                transactionLog.add(0, initialTx);
            }
        }
        auditSuccess(actorUsername, "CREATE_ACCOUNT", accountNumber,
                "Created " + type + " account with initial balance " + normalizedInitial);
        return account;
    }

    /**
     * Deposits a positive amount into the specified account.
     *
     * @param accountNumber target account number
     * @param amount        amount to deposit (> 0)
     * @return updated account
     * @throws BankException on invalid amount, missing account, or DB error
     */
    public Account deposit(String accountNumber, BigDecimal amount) throws BankException {
        return deposit(accountNumber, amount, SYSTEM_USER);
    }

    /**
     * Deposits a positive amount into the specified account and records audit/fraud events.
     *
     * @param accountNumber target account number
     * @param amount        amount to deposit (> 0)
     * @param actorUsername acting username
     * @return updated account
     * @throws BankException on invalid amount, missing account, or DB error
     */
    public Account deposit(String accountNumber, BigDecimal amount, String actorUsername) throws BankException {
        BigDecimal normalized = ValidationUtil.requirePositiveAmount(amount);
        ReentrantLock lock = lockFor(accountNumber);
        lock.lock();
        try {
            List<Transaction> priorHistory = snapshotHistoryForAccount(accountNumber);
            LocalDateTime now = LocalDateTime.now();
            Account updatedAccount;
            Transaction tx;

            try (Connection conn = dbConnection.getConnection()) {
                boolean originalAutoCommit = conn.getAutoCommit();
                conn.setAutoCommit(false);
                try {
                    updatedAccount = loadAccountForUpdate(conn, accountNumber);
                    updatedAccount.deposit(normalized);
                    accountDAO.updateBalance(conn, accountNumber, updatedAccount.getBalance());
                    tx = new Transaction(0, TransactionType.DEPOSIT, normalized, now, accountNumber, null);
                    transactionDAO.insert(conn, tx);
                    conn.commit();
                } catch (Exception ex) {
                    rollbackQuietly(conn, ex);
                    auditFailure(actorUsername, "DEPOSIT", accountNumber, ex.getMessage());
                    throw wrapException("Deposit failed", ex);
                } finally {
                    restoreAutoCommit(conn, originalAutoCommit);
                }
            } catch (SQLException ex) {
                auditFailure(actorUsername, "DEPOSIT", accountNumber, ex.getMessage());
                throw new BankException("Database error during deposit", ex);
            }

            syncCacheAfterOperation(updatedAccount, tx);
            evaluateFraud(actorUsername, accountNumber, normalized, priorHistory, now);
            auditSuccess(actorUsername, "DEPOSIT", accountNumber,
                    "Deposited " + normalized + "; new balance=" + updatedAccount.getBalance());
            return updatedAccount;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Withdraws a positive amount from the specified account, enforcing balance/overdraft and daily limit.
     *
     * @param accountNumber target account number
     * @param amount        amount to withdraw (> 0)
     * @return updated account
     * @throws BankException on invalid amount, missing account, insufficient funds, or daily limit exceeded
     */
    public Account withdraw(String accountNumber, BigDecimal amount) throws BankException {
        return withdraw(accountNumber, amount, SYSTEM_USER);
    }

    /**
     * Withdraws a positive amount from the specified account and records audit/fraud events.
     *
     * @param accountNumber target account number
     * @param amount        amount to withdraw (> 0)
     * @param actorUsername acting username
     * @return updated account
     * @throws BankException on validation, balance, daily limit, or DB failure
     */
    public Account withdraw(String accountNumber, BigDecimal amount, String actorUsername) throws BankException {
        BigDecimal normalized = ValidationUtil.requirePositiveAmount(amount);
        ReentrantLock lock = lockFor(accountNumber);
        lock.lock();
        try {
            List<Transaction> priorHistory = snapshotHistoryForAccount(accountNumber);
            LocalDateTime now = LocalDateTime.now();
            Account updatedAccount;
            Transaction tx;

            try (Connection conn = dbConnection.getConnection()) {
                boolean originalAutoCommit = conn.getAutoCommit();
                conn.setAutoCommit(false);
                try {
                    updatedAccount = loadAccountForUpdate(conn, accountNumber);
                    enforceDailyLimit(conn, accountNumber, normalized, now);
                    updatedAccount.withdraw(normalized);
                    accountDAO.updateBalance(conn, accountNumber, updatedAccount.getBalance());
                    tx = new Transaction(0, TransactionType.WITHDRAW, normalized, now, accountNumber, null);
                    transactionDAO.insert(conn, tx);
                    conn.commit();
                } catch (Exception ex) {
                    rollbackQuietly(conn, ex);
                    auditFailure(actorUsername, "WITHDRAW", accountNumber, ex.getMessage());
                    throw wrapException("Withdrawal failed", ex);
                } finally {
                    restoreAutoCommit(conn, originalAutoCommit);
                }
            } catch (SQLException ex) {
                auditFailure(actorUsername, "WITHDRAW", accountNumber, ex.getMessage());
                throw new BankException("Database error during withdrawal", ex);
            }

            syncCacheAfterOperation(updatedAccount, tx);
            evaluateFraud(actorUsername, accountNumber, normalized, priorHistory, now);
            auditSuccess(actorUsername, "WITHDRAW", accountNumber,
                    "Withdrew " + normalized + "; new balance=" + updatedAccount.getBalance());
            return updatedAccount;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Atomically transfers funds from one account to another using deadlock-free lock ordering
     * and an atomic JDBC transaction.
     *
     * @param fromAccountNumber source account number
     * @param toAccountNumber   destination account number
     * @param amount            amount to transfer (> 0)
     * @throws BankException on validation, balance, daily limit, or DB failure
     */
    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount)
            throws BankException {
        transfer(fromAccountNumber, toAccountNumber, amount, SYSTEM_USER);
    }

    /**
     * Atomically transfers funds between two accounts and records audit/fraud events.
     *
     * @param fromAccountNumber source account number
     * @param toAccountNumber   destination account number
     * @param amount            amount to transfer (> 0)
     * @param actorUsername     acting username
     * @throws BankException on validation, balance, daily limit, or DB failure
     */
    public void transfer(String fromAccountNumber,
                         String toAccountNumber,
                         BigDecimal amount,
                         String actorUsername) throws BankException {
        BigDecimal normalized = ValidationUtil.requirePositiveAmount(amount);
        if (fromAccountNumber == null || toAccountNumber == null
                || fromAccountNumber.isBlank() || toAccountNumber.isBlank()) {
            throw new InvalidAmountException("Source and destination account numbers are required");
        }
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new InvalidAmountException("Cannot transfer to the same account");
        }

        String firstKey = fromAccountNumber.compareTo(toAccountNumber) <= 0 ? fromAccountNumber : toAccountNumber;
        String secondKey = fromAccountNumber.compareTo(toAccountNumber) <= 0 ? toAccountNumber : fromAccountNumber;

        ReentrantLock firstLock = lockFor(firstKey);
        ReentrantLock secondLock = lockFor(secondKey);
        firstLock.lock();
        secondLock.lock();
        try {
            List<Transaction> priorHistory = snapshotHistoryForAccount(fromAccountNumber);
            LocalDateTime now = LocalDateTime.now();
            Account fromAccount;
            Account toAccount;
            Transaction debitTx;
            Transaction creditTx;

            try (Connection conn = dbConnection.getConnection()) {
                boolean originalAutoCommit = conn.getAutoCommit();
                conn.setAutoCommit(false);
                try {
                    // Lock DB rows in consistent lexicographical order to prevent SQL deadlocks
                    Account firstDb = loadAccountForUpdate(conn, firstKey);
                    Account secondDb = loadAccountForUpdate(conn, secondKey);
                    fromAccount = firstKey.equals(fromAccountNumber) ? firstDb : secondDb;
                    toAccount = firstKey.equals(toAccountNumber) ? firstDb : secondDb;

                    enforceDailyLimit(conn, fromAccountNumber, normalized, now);
                    fromAccount.withdraw(normalized);
                    toAccount.deposit(normalized);

                    accountDAO.updateBalance(conn, fromAccount.getAccountNumber(), fromAccount.getBalance());
                    accountDAO.updateBalance(conn, toAccount.getAccountNumber(), toAccount.getBalance());

                    debitTx = new Transaction(0, TransactionType.TRANSFER, normalized, now,
                            fromAccountNumber, toAccountNumber);
                    creditTx = new Transaction(0, TransactionType.DEPOSIT, normalized, now,
                            toAccountNumber, fromAccountNumber);
                    transactionDAO.insert(conn, debitTx);
                    transactionDAO.insert(conn, creditTx);

                    conn.commit();
                } catch (Exception ex) {
                    rollbackQuietly(conn, ex);
                    auditFailure(actorUsername, "TRANSFER", fromAccountNumber,
                            "Transfer to " + toAccountNumber + " failed: " + ex.getMessage());
                    throw wrapException("Transfer failed", ex);
                } finally {
                    restoreAutoCommit(conn, originalAutoCommit);
                }
            } catch (SQLException ex) {
                auditFailure(actorUsername, "TRANSFER", fromAccountNumber, ex.getMessage());
                throw new BankException("Database error during transfer", ex);
            }

            syncCacheAfterOperation(fromAccount, debitTx);
            syncCacheAfterOperation(toAccount, creditTx);
            evaluateFraud(actorUsername, fromAccountNumber, normalized, priorHistory, now);
            auditSuccess(actorUsername, "TRANSFER", fromAccountNumber,
                    "Transferred " + normalized + " to " + toAccountNumber);
        } finally {
            secondLock.unlock();
            firstLock.unlock();
        }
    }

    /**
     * Retrieves the current balance for the specified account.
     *
     * @param accountNumber target account number
     * @return current balance scaled to 2 decimal places
     * @throws BankException if account is not found or DB read fails
     */
    public BigDecimal getBalance(String accountNumber) throws BankException {
        return getAccount(accountNumber).getBalance();
    }

    /**
     * Retrieves an account by account number (checking cache first, then database).
     *
     * @param accountNumber target account number
     * @return account domain object
     * @throws BankException if missing or DB read fails
     */
    public Account getAccount(String accountNumber) throws BankException {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new AccountNotFoundException("Account number must not be blank");
        }
        synchronized (cacheLock) {
            Account cached = accountCache.get(accountNumber);
            if (cached != null) {
                return cached;
            }
        }
        try {
            Account fromDb = accountDAO.findByAccountNumber(accountNumber)
                    .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNumber));
            synchronized (cacheLock) {
                accountCache.put(accountNumber, fromDb);
            }
            return fromDb;
        } catch (SQLException ex) {
            throw new BankException("Failed to fetch account " + accountNumber, ex);
        }
    }

    /**
     * Retrieves all accounts in the system.
     *
     * @return list of all accounts
     * @throws BankException on DB failure
     */
    public List<Account> getAllAccounts() throws BankException {
        try {
            List<Account> accounts = accountDAO.findAll();
            synchronized (cacheLock) {
                accountCache.clear();
                for (Account account : accounts) {
                    accountCache.put(account.getAccountNumber(), account);
                }
            }
            return accounts;
        } catch (SQLException ex) {
            throw new BankException("Failed to retrieve accounts", ex);
        }
    }

    /**
     * Retrieves all accounts belonging to a specific customer.
     *
     * @param customerId customer database ID
     * @return list of matching accounts
     * @throws BankException on DB failure
     */
    public List<Account> getAccountsByCustomerId(int customerId) throws BankException {
        try {
            return accountDAO.findByCustomerId(customerId);
        } catch (SQLException ex) {
            throw new BankException("Failed to retrieve accounts for customer " + customerId, ex);
        }
    }

    /**
     * Retrieves a customer record by ID.
     *
     * @param customerId customer database ID
     * @return customer if found
     * @throws BankException if not found or DB failure
     */
    public Customer getCustomerById(int customerId) throws BankException {
        try {
            return customerDAO.findById(customerId)
                    .orElseThrow(() -> new BankException("Customer not found: " + customerId));
        } catch (SQLException ex) {
            throw new BankException("Failed to retrieve customer " + customerId, ex);
        }
    }

    /**
     * Retrieves all transactions for a given account.
     *
     * @param accountNumber target account number
     * @return ordered list of transactions
     * @throws BankException if account does not exist or DB error occurs
     */
    public List<Transaction> getHistory(String accountNumber) throws BankException {
        getAccount(accountNumber);
        try {
            return transactionDAO.findByAccountNumber(accountNumber);
        } catch (SQLException ex) {
            throw new BankException("Failed to load history for account " + accountNumber, ex);
        }
    }

    /**
     * Retrieves transactions for an account filtered using Java Streams.
     *
     * @param accountNumber target account number
     * @param from          optional inclusive start date-time
     * @param to            optional inclusive end date-time
     * @param type          optional transaction type
     * @param minAmount     optional minimum amount
     * @param maxAmount     optional maximum amount
     * @return filtered list of transactions
     * @throws BankException if account does not exist or DB error occurs
     */
    public List<Transaction> getHistory(String accountNumber,
                                        LocalDateTime from,
                                        LocalDateTime to,
                                        TransactionType type,
                                        BigDecimal minAmount,
                                        BigDecimal maxAmount) throws BankException {
        List<Transaction> allForAccount = getHistory(accountNumber);
        return allForAccount.stream()
                .filter(tx -> from == null || (tx.getDate() != null && !tx.getDate().isBefore(from)))
                .filter(tx -> to == null || (tx.getDate() != null && !tx.getDate().isAfter(to)))
                .filter(tx -> type == null || tx.getType() == type)
                .filter(tx -> minAmount == null || (tx.getAmount() != null && tx.getAmount().compareTo(minAmount) >= 0))
                .filter(tx -> maxAmount == null || (tx.getAmount() != null && tx.getAmount().compareTo(maxAmount) <= 0))
                .toList();
    }

    /**
     * Retrieves all transactions across all accounts.
     *
     * @return list of all transactions
     * @throws BankException on DB error
     */
    public List<Transaction> getAllTransactions() throws BankException {
        try {
            return transactionDAO.findAll();
        } catch (SQLException ex) {
            throw new BankException("Failed to load all transactions", ex);
        }
    }

    /**
     * Applies monthly interest (Savings) and withdrawal fees (Checking) across all accounts.
     *
     * @param actorUsername admin username triggering the batch
     * @return map of accountNumber to applied signed adjustment
     * @throws BankException on DB error
     */
    public Map<String, BigDecimal> applyMonthlyInterestAndFees(String actorUsername) throws BankException {
        Map<String, BigDecimal> adjustments = new LinkedHashMap<>();
        try (Connection conn = dbConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                List<Account> allAccounts = accountDAO.findAll();
                for (Account account : allAccounts) {
                    ReentrantLock lock = lockFor(account.getAccountNumber());
                    lock.lock();
                    try {
                        Account target = account;
                        synchronized (cacheLock) {
                            Account cached = accountCache.get(account.getAccountNumber());
                            if (cached != null) {
                                target = cached;
                            }
                        }
                        BigDecimal adjustment = target.applyMonthlyAdjustment();
                        adjustments.put(target.getAccountNumber(), adjustment);
                        if (adjustment.compareTo(BigDecimal.ZERO) != 0) {
                            accountDAO.updateBalance(conn, target.getAccountNumber(), target.getBalance());
                            TransactionType txType = adjustment.compareTo(BigDecimal.ZERO) > 0
                                    ? TransactionType.DEPOSIT
                                    : TransactionType.WITHDRAW;
                            Transaction tx = new Transaction(0, txType, adjustment.abs(),
                                    LocalDateTime.now(), target.getAccountNumber(), null);
                            transactionDAO.insert(conn, tx);
                            syncCacheAfterOperation(target, tx);
                        } else {
                            synchronized (cacheLock) {
                                accountCache.put(target.getAccountNumber(), target);
                            }
                        }
                    } finally {
                        lock.unlock();
                    }
                }
                conn.commit();
            } catch (Exception ex) {
                rollbackQuietly(conn, ex);
                auditFailure(actorUsername, "MONTHLY_INTEREST_FEES", null, ex.getMessage());
                throw wrapException("Monthly interest and fees batch failed", ex);
            } finally {
                restoreAutoCommit(conn, originalAutoCommit);
            }
        } catch (SQLException ex) {
            throw new BankException("Database error during monthly interest/fees batch", ex);
        }

        auditSuccess(actorUsername, "MONTHLY_INTEREST_FEES", null,
                "Applied monthly interest/fees across " + adjustments.size() + " accounts");
        return adjustments;
    }

    /**
     * Returns an immutable copy of the current in-memory account cache.
     *
     * @return snapshot map of cached accounts
     */
    public Map<String, Account> getAccountCacheSnapshot() {
        synchronized (cacheLock) {
            return Map.copyOf(accountCache);
        }
    }

    /**
     * Returns an immutable copy of the current in-memory transaction log.
     *
     * @return snapshot list of cached transactions
     */
    public List<Transaction> getTransactionLogSnapshot() {
        synchronized (cacheLock) {
            return List.copyOf(transactionLog);
        }
    }

    private Account loadAccountForUpdate(Connection conn, String accountNumber)
            throws SQLException, AccountNotFoundException {
        Account dbAccount = accountDAO.findByAccountNumberForUpdate(conn, accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNumber));
        // Preserve in-memory monthly withdrawal count if already cached for CheckingAccount
        synchronized (cacheLock) {
            Account cached = accountCache.get(accountNumber);
            if (cached instanceof com.bank.model.CheckingAccount cachedChecking
                    && dbAccount instanceof com.bank.model.CheckingAccount dbChecking) {
                dbChecking.setMonthlyWithdrawalCount(cachedChecking.getMonthlyWithdrawalCount());
            }
        }
        return dbAccount;
    }

    private void enforceDailyLimit(Connection conn,
                                   String accountNumber,
                                   BigDecimal requestedAmount,
                                   LocalDateTime now) throws SQLException, DailyLimitExceededException {
        LocalDate today = now.toLocalDate();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();
        BigDecimal usedToday = transactionDAO.sumDailyOutflow(conn, accountNumber, startOfDay, endOfDay);
        if (usedToday == null) {
            usedToday = BigDecimal.ZERO;
        }
        BigDecimal projected = usedToday.add(requestedAmount).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        if (projected.compareTo(dailyLimit) > 0) {
            throw new DailyLimitExceededException(
                    "Daily withdrawal limit of " + dailyLimit + " exceeded for account " + accountNumber
                            + ". Already used today: " + usedToday + ", requested: " + requestedAmount);
        }
    }

    private void syncCacheAfterOperation(Account updatedAccount, Transaction tx) {
        synchronized (cacheLock) {
            accountCache.put(updatedAccount.getAccountNumber(), updatedAccount);
            if (tx != null) {
                transactionLog.add(0, tx);
            }
        }
    }

    private List<Transaction> snapshotHistoryForAccount(String accountNumber) {
        synchronized (cacheLock) {
            return transactionLog.stream()
                    .filter(t -> accountNumber.equals(t.getAccountNumber()))
                    .toList();
        }
    }

    private void evaluateFraud(String actorUsername,
                               String accountNumber,
                               BigDecimal amount,
                               List<Transaction> priorHistory,
                               LocalDateTime now) {
        if (fraudDetectionService != null) {
            fraudDetectionService.evaluate(actorUsername, accountNumber, amount, priorHistory, now);
        }
    }

    private ReentrantLock lockFor(String accountNumber) {
        return accountLocks.computeIfAbsent(accountNumber, k -> new ReentrantLock());
    }

    private String generateUniqueAccountNumber() {
        String candidate = AccountNumberGenerator.generate();
        synchronized (cacheLock) {
            while (accountCache.containsKey(candidate)) {
                candidate = AccountNumberGenerator.generate();
            }
        }
        return candidate;
    }

    private void rollbackQuietly(Connection conn, Exception originalEx) {
        try {
            conn.rollback();
        } catch (SQLException rollbackEx) {
            LOGGER.error("JDBC rollback failed after error [{}]: {}",
                    originalEx.getMessage(), rollbackEx.getMessage(), rollbackEx);
        }
    }

    private void restoreAutoCommit(Connection conn, boolean originalAutoCommit) {
        try {
            conn.setAutoCommit(originalAutoCommit);
        } catch (SQLException ex) {
            LOGGER.error("Failed to restore JDBC autoCommit state: {}", ex.getMessage(), ex);
        }
    }

    private BankException wrapException(String prefix, Exception ex) {
        if (ex instanceof BankException bankEx) {
            return bankEx;
        }
        return new BankException(prefix + ": " + ex.getMessage(), ex);
    }

    private void auditSuccess(String username, String action, String accountNumber, String details) {
        if (auditService != null) {
            auditService.log(username, action, details, accountNumber, AuditService.FLAG_NORMAL);
        }
    }

    private void auditFailure(String username, String action, String accountNumber, String details) {
        if (auditService != null) {
            auditService.log(username, action + "_FAILED", details, accountNumber, AuditService.FLAG_FAILED);
        }
    }
}
