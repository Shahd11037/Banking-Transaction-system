package com.bank.dao;

import com.bank.model.Transaction;
import com.bank.model.TransactionType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for {@link Transaction} records.
 */
public class TransactionDAO {

    private final DBConnection dbConnection;

    /**
     * Constructs a TransactionDAO using the given connection manager.
     *
     * @param dbConnection connection manager
     */
    public TransactionDAO(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    /**
     * Inserts a transaction using a fresh connection.
     *
     * @param tx transaction to persist
     * @return persisted transaction with generated ID
     * @throws SQLException on database error
     */
    public Transaction insert(Transaction tx) throws SQLException {
        try (Connection conn = dbConnection.getConnection()) {
            return insert(conn, tx);
        }
    }

    /**
     * Inserts a transaction within an existing JDBC connection/transaction.
     *
     * @param conn active JDBC connection
     * @param tx   transaction to persist
     * @return persisted transaction with generated ID
     * @throws SQLException on database error
     */
    public Transaction insert(Connection conn, Transaction tx) throws SQLException {
        String sql = "INSERT INTO dbo.transactions (account_number, type, amount, target_account, date) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, tx.getAccountNumber());
            stmt.setString(2, tx.getType().name());
            stmt.setBigDecimal(3, tx.getAmount());
            if (tx.getTargetAccountNumber() != null) {
                stmt.setString(4, tx.getTargetAccountNumber());
            } else {
                stmt.setNull(4, Types.VARCHAR);
            }
            stmt.setTimestamp(5, Timestamp.valueOf(tx.getDate()));
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    tx.setId(keys.getInt(1));
                }
            }
            return tx;
        }
    }

    /**
     * Retrieves all transactions ordered by date descending.
     *
     * @return list of all transactions
     * @throws SQLException on database error
     */
    public List<Transaction> findAll() throws SQLException {
        String sql = "SELECT id, account_number, type, amount, target_account, date "
                + "FROM dbo.transactions ORDER BY date DESC, id DESC";
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /**
     * Retrieves all transactions for a given account number ordered by date descending.
     *
     * @param accountNumber account identifier
     * @return list of transactions for the account
     * @throws SQLException on database error
     */
    public List<Transaction> findByAccountNumber(String accountNumber) throws SQLException {
        String sql = "SELECT id, account_number, type, amount, target_account, date "
                + "FROM dbo.transactions WHERE account_number = ? ORDER BY date DESC, id DESC";
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Queries transactions using optional filter criteria with parameterized SQL predicates.
     *
     * @param accountNumber account number (required)
     * @param from          optional inclusive start timestamp
     * @param to            optional inclusive end timestamp
     * @param type          optional transaction type
     * @param minAmount     optional minimum amount
     * @param maxAmount     optional maximum amount
     * @return matching transactions ordered by date descending
     * @throws SQLException on database error
     */
    public List<Transaction> findFiltered(String accountNumber,
                                          LocalDateTime from,
                                          LocalDateTime to,
                                          TransactionType type,
                                          BigDecimal minAmount,
                                          BigDecimal maxAmount) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT id, account_number, type, amount, target_account, date "
                        + "FROM dbo.transactions WHERE account_number = ?");
        List<Object> params = new ArrayList<>();
        params.add(accountNumber);

        if (from != null) {
            sql.append(" AND date >= ?");
            params.add(Timestamp.valueOf(from));
        }
        if (to != null) {
            sql.append(" AND date <= ?");
            params.add(Timestamp.valueOf(to));
        }
        if (type != null) {
            sql.append(" AND type = ?");
            params.add(type.name());
        }
        if (minAmount != null) {
            sql.append(" AND amount >= ?");
            params.add(minAmount);
        }
        if (maxAmount != null) {
            sql.append(" AND amount <= ?");
            params.add(maxAmount);
        }
        sql.append(" ORDER BY date DESC, id DESC");

        List<Transaction> results = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    /**
     * Computes the total outgoing withdrawals and transfers for an account within a time window.
     *
     * @param conn          active JDBC connection
     * @param accountNumber account identifier
     * @param startOfDay    inclusive start timestamp
     * @param endOfDay      exclusive end timestamp
     * @return sum of outgoing amounts (zero if none)
     * @throws SQLException on database error
     */
    public BigDecimal sumDailyOutflow(Connection conn,
                                      String accountNumber,
                                      LocalDateTime startOfDay,
                                      LocalDateTime endOfDay) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total "
                + "FROM dbo.transactions "
                + "WHERE account_number = ? AND type IN ('WITHDRAW', 'TRANSFER') "
                + "AND date >= ? AND date < ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber);
            stmt.setTimestamp(2, Timestamp.valueOf(startOfDay));
            stmt.setTimestamp(3, Timestamp.valueOf(endOfDay));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    BigDecimal total = rs.getBigDecimal("total");
                    return total != null ? total : BigDecimal.ZERO;
                }
                return BigDecimal.ZERO;
            }
        }
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("date");
        return new Transaction(
                rs.getInt("id"),
                TransactionType.valueOf(rs.getString("type")),
                rs.getBigDecimal("amount"),
                ts != null ? ts.toLocalDateTime() : LocalDateTime.now(),
                rs.getString("account_number"),
                rs.getString("target_account"));
    }
}
