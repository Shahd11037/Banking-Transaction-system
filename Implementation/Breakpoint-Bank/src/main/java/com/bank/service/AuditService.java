package com.bank.service;

import com.bank.dao.AuditLogDAO;
import com.bank.model.AuditLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Records sensitive banking operations and security events to the audit log and SLF4J log.
 */
public class AuditService {

    /** Flag indicating a routine operation. */
    public static final String FLAG_NORMAL = "NORMAL";
    /** Flag indicating a suspicious or high-risk operation. */
    public static final String FLAG_SUSPICIOUS = "SUSPICIOUS";
    /** Flag indicating a failed operation or security rejection. */
    public static final String FLAG_FAILED = "FAILED";

    private static final Logger LOGGER = LoggerFactory.getLogger(AuditService.class);

    private final AuditLogDAO auditLogDAO;

    /**
     * Constructs an AuditService with the required DAO.
     *
     * @param auditLogDAO audit log DAO
     */
    public AuditService(AuditLogDAO auditLogDAO) {
        this.auditLogDAO = auditLogDAO;
    }

    /**
     * Records an audit event using its own database connection.
     *
     * @param username      acting user
     * @param action        operation identifier
     * @param details       descriptive summary
     * @param accountNumber affected account number (nullable)
     * @param flag          risk/status flag
     */
    public void log(String username, String action, String details, String accountNumber, String flag) {
        AuditLog entry = buildEntry(username, action, details, accountNumber, flag);
        logToSlf4j(entry);
        try {
            auditLogDAO.insert(entry);
        } catch (SQLException ex) {
            LOGGER.error("Failed to persist audit log entry [action={}, account={}]: {}",
                    action, accountNumber, ex.getMessage(), ex);
        }
    }

    /**
     * Records an audit event within an existing JDBC connection.
     *
     * @param conn          active JDBC connection
     * @param username      acting user
     * @param action        operation identifier
     * @param details       descriptive summary
     * @param accountNumber affected account number (nullable)
     * @param flag          risk/status flag
     */
    public void log(Connection conn,
                    String username,
                    String action,
                    String details,
                    String accountNumber,
                    String flag) {
        AuditLog entry = buildEntry(username, action, details, accountNumber, flag);
        logToSlf4j(entry);
        try {
            auditLogDAO.insert(conn, entry);
        } catch (SQLException ex) {
            LOGGER.error("Failed to persist transactional audit log [action={}, account={}]: {}",
                    action, accountNumber, ex.getMessage(), ex);
        }
    }

    /**
     * Retrieves all audit log entries.
     *
     * @return list of audit entries
     * @throws SQLException on database error
     */
    public List<AuditLog> getAllLogs() throws SQLException {
        return auditLogDAO.findAll();
    }

    /**
     * Retrieves audit log entries for a specific account.
     *
     * @param accountNumber target account number
     * @return matching audit entries
     * @throws SQLException on database error
     */
    public List<AuditLog> getLogsForAccount(String accountNumber) throws SQLException {
        return auditLogDAO.findByAccountNumber(accountNumber);
    }

    private AuditLog buildEntry(String username,
                                String action,
                                String details,
                                String accountNumber,
                                String flag) {
        String safeUser = (username == null || username.isBlank()) ? "SYSTEM" : username;
        String safeFlag = (flag == null || flag.isBlank()) ? FLAG_NORMAL : flag;
        return new AuditLog(0, safeUser, action, details, accountNumber, safeFlag, LocalDateTime.now());
    }

    private void logToSlf4j(AuditLog entry) {
        if (FLAG_SUSPICIOUS.equals(entry.getFlag()) || FLAG_FAILED.equals(entry.getFlag())) {
            LOGGER.warn("AUDIT [{}] user={} action={} account={} details={}",
                    entry.getFlag(), entry.getUsername(), entry.getAction(),
                    entry.getAccountNumber(), entry.getDetails());
        } else {
            LOGGER.info("AUDIT [{}] user={} action={} account={} details={}",
                    entry.getFlag(), entry.getUsername(), entry.getAction(),
                    entry.getAccountNumber(), entry.getDetails());
        }
    }
}
