package com.bank.dao;

import com.bank.factory.AccountFactory;
import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.model.Customer;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC Data Access Object for {@link Account} persistence with row-level locking support.
 */
public class AccountDAO {

    private static final String BASE_SELECT =
            "SELECT a.account_number, a.customer_id, a.owner, a.type, a.balance, a.overdraft_limit, a.created_at, "
                    + "c.name AS customer_name, c.phone AS customer_phone "
                    + "FROM dbo.accounts a ";

    private static final String LOCKED_SELECT =
            "SELECT a.account_number, a.customer_id, a.owner, a.type, a.balance, a.overdraft_limit, a.created_at, "
                    + "c.name AS customer_name, c.phone AS customer_phone "
                    + "FROM dbo.accounts a WITH (UPDLOCK, ROWLOCK) "
                    + "JOIN dbo.customers c ON a.customer_id = c.id "
                    + "WHERE a.account_number = ?";

    private final DBConnection dbConnection;

    /**
     * Constructs an AccountDAO using the given connection manager.
     *
     * @param dbConnection connection manager
     */
    public AccountDAO(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    /**
     * Inserts a new bank account using a fresh connection.
     *
     * @param account account to persist
     * @throws SQLException on database error
     */
    public void insert(Account account) throws SQLException {
        try (Connection conn = dbConnection.getConnection()) {
            insert(conn, account);
        }
    }

    /**
     * Inserts a new bank account within an existing JDBC connection.
     *
     * @param conn    active JDBC connection
     * @param account account to persist
     * @throws SQLException on database error
     */
    public void insert(Connection conn, Account account) throws SQLException {
        String sql = "INSERT INTO dbo.accounts "
                + "(account_number, customer_id, owner, type, balance, overdraft_limit, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, account.getAccountNumber());
            stmt.setInt(2, account.getOwner().getId());
            stmt.setString(3, account.getOwner().getName());
            stmt.setString(4, account.getType().name());
            stmt.setBigDecimal(5, account.getBalance());
            stmt.setBigDecimal(6, account.getOverdraftLimit());
            stmt.setTimestamp(7, Timestamp.valueOf(account.getCreatedAt()));
            stmt.executeUpdate();
        }
    }

    /**
     * Updates an account's balance using a fresh connection.
     *
     * @param accountNumber account identifier
     * @param newBalance    updated balance
     * @return true if a row was updated
     * @throws SQLException on database error
     */
    public boolean updateBalance(String accountNumber, BigDecimal newBalance) throws SQLException {
        try (Connection conn = dbConnection.getConnection()) {
            return updateBalance(conn, accountNumber, newBalance);
        }
    }

    /**
     * Updates an account's balance within an existing JDBC connection/transaction.
     *
     * @param conn          active JDBC connection
     * @param accountNumber account identifier
     * @param newBalance    updated balance
     * @return true if a row was updated
     * @throws SQLException on database error
     */
    public boolean updateBalance(Connection conn, String accountNumber, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE dbo.accounts SET balance = ? WHERE account_number = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, newBalance);
            stmt.setString(2, accountNumber);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Finds an account by account number using a fresh connection.
     *
     * @param accountNumber account identifier
     * @return optional account
     * @throws SQLException on database error
     */
    public Optional<Account> findByAccountNumber(String accountNumber) throws SQLException {
        try (Connection conn = dbConnection.getConnection()) {
            return findByAccountNumber(conn, accountNumber);
        }
    }

    /**
     * Finds an account by account number using an existing connection.
     *
     * @param conn          active JDBC connection
     * @param accountNumber account identifier
     * @return optional account
     * @throws SQLException on database error
     */
    public Optional<Account> findByAccountNumber(Connection conn, String accountNumber) throws SQLException {
        String sql = BASE_SELECT
                + "JOIN dbo.customers c ON a.customer_id = c.id "
                + "WHERE a.account_number = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    /**
     * Finds an account by account number while acquiring SQL Server {@code WITH (UPDLOCK, ROWLOCK)}
     * inside an active transaction to prevent lost updates under concurrent writes.
     *
     * @param conn          active JDBC transaction connection
     * @param accountNumber account identifier
     * @return optional account
     * @throws SQLException on database error
     */
    public Optional<Account> findByAccountNumberForUpdate(Connection conn, String accountNumber) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(LOCKED_SELECT)) {
            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    /**
     * Retrieves all accounts in the database.
     *
     * @return list of all accounts
     * @throws SQLException on database error
     */
    public List<Account> findAll() throws SQLException {
        String sql = BASE_SELECT + "JOIN dbo.customers c ON a.customer_id = c.id ORDER BY a.created_at";
        List<Account> accounts = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                accounts.add(mapRow(rs));
            }
        }
        return accounts;
    }

    /**
     * Retrieves all accounts belonging to a specific customer.
     *
     * @param customerId owner customer ID
     * @return list of matching accounts
     * @throws SQLException on database error
     */
    public List<Account> findByCustomerId(int customerId) throws SQLException {
        String sql = BASE_SELECT
                + "JOIN dbo.customers c ON a.customer_id = c.id "
                + "WHERE a.customer_id = ? ORDER BY a.created_at";
        List<Account> accounts = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapRow(rs));
                }
            }
        }
        return accounts;
    }

    private Account mapRow(ResultSet rs) throws SQLException {
        Customer owner = new Customer(
                rs.getInt("customer_id"),
                rs.getString("customer_name"),
                rs.getString("customer_phone"));
        AccountType type = AccountType.valueOf(rs.getString("type"));
        BigDecimal balance = rs.getBigDecimal("balance");
        BigDecimal overdraft = rs.getBigDecimal("overdraft_limit");
        Timestamp createdTs = rs.getTimestamp("created_at");
        LocalDateTime createdAt = createdTs != null ? createdTs.toLocalDateTime() : LocalDateTime.now();

        return AccountFactory.createAccount(
                type,
                rs.getString("account_number"),
                owner,
                balance,
                overdraft,
                createdAt);
    }
}
