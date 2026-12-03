package com.bank.dao;

import com.bank.model.AuditLog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for {@link AuditLog} entries.
 */
public class AuditLogDAO {

    private final DBConnection dbConnection;

    /**
     * Constructs an AuditLogDAO using the given connection manager.
     *
     * @param dbConnection connection manager
     */
    public AuditLogDAO(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    /**
     * Inserts an audit log entry using a fresh connection.
     *
     * @param entry audit log entry
     * @throws SQLException on database error
     */
    public void insert(AuditLog entry) throws SQLException {
        try (Connection conn = dbConnection.getConnection()) {
            insert(conn, entry);
        }
    }

    /**
     * Inserts an audit log entry within an existing JDBC connection.
     *
     * @param conn  active JDBC connection
     * @param entry audit log entry
     * @throws SQLException on database error
     */
    public void insert(Connection conn, AuditLog entry) throws SQLException {
        String sql = "INSERT INTO dbo.audit_log (username, action, details, account_number, flag, timestamp) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, entry.getUsername());
            stmt.setString(2, entry.getAction());
            stmt.setString(3, entry.getDetails());
            stmt.setString(4, entry.getAccountNumber());
            stmt.setString(5, entry.getFlag());
            LocalDateTime ts = entry.getTimestamp() != null ? entry.getTimestamp() : LocalDateTime.now();
            stmt.setTimestamp(6, Timestamp.valueOf(ts));
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    entry.setId(keys.getInt(1));
                }
            }
        }
    }

    /**
     * Retrieves all audit log entries ordered newest first.
     *
     * @return list of audit entries
     * @throws SQLException on database error
     */
    public List<AuditLog> findAll() throws SQLException {
        String sql = "SELECT id, username, action, details, account_number, flag, timestamp "
                + "FROM dbo.audit_log ORDER BY timestamp DESC, id DESC";
        List<AuditLog> entries = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                entries.add(mapRow(rs));
            }
        }
        return entries;
    }

    /**
     * Retrieves audit log entries filtered by account number.
     *
     * @param accountNumber account number
     * @return matching audit entries
     * @throws SQLException on database error
     */
    public List<AuditLog> findByAccountNumber(String accountNumber) throws SQLException {
        String sql = "SELECT id, username, action, details, account_number, flag, timestamp "
                + "FROM dbo.audit_log WHERE account_number = ? ORDER BY timestamp DESC, id DESC";
        List<AuditLog> entries = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    entries.add(mapRow(rs));
                }
            }
        }
        return entries;
    }

    private AuditLog mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("timestamp");
        return new AuditLog(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("action"),
                rs.getString("details"),
                rs.getString("account_number"),
                rs.getString("flag"),
                ts != null ? ts.toLocalDateTime() : LocalDateTime.now());
    }
}
