package com.bank.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents an entry in the security and compliance audit log.
 */
public class AuditLog {

    private int id;
    private String username;
    private String action;
    private String details;
    private String accountNumber;
    private String flag;
    private LocalDateTime timestamp;

    /**
     * Default constructor.
     */
    public AuditLog() {
    }

    /**
     * Constructs an AuditLog entry with all fields.
     *
     * @param id            database identifier
     * @param username      acting username (or SYSTEM)
     * @param action        operation name
     * @param details       descriptive details
     * @param accountNumber affected account number (nullable)
     * @param flag          risk flag such as NORMAL or SUSPICIOUS
     * @param timestamp     UTC/local event timestamp
     */
    public AuditLog(int id,
                    String username,
                    String action,
                    String details,
                    String accountNumber,
                    String flag,
                    LocalDateTime timestamp) {
        this.id = id;
        this.username = username;
        this.action = action;
        this.details = details;
        this.accountNumber = accountNumber;
        this.flag = flag;
        this.timestamp = timestamp;
    }

    /** @return audit entry ID */
    public int getId() {
        return id;
    }

    /** @param id audit entry ID */
    public void setId(int id) {
        this.id = id;
    }

    /** @return acting username */
    public String getUsername() {
        return username;
    }

    /** @param username acting username */
    public void setUsername(String username) {
        this.username = username;
    }

    /** @return action name */
    public String getAction() {
        return action;
    }

    /** @param action action name */
    public void setAction(String action) {
        this.action = action;
    }

    /** @return event details */
    public String getDetails() {
        return details;
    }

    /** @param details event details */
    public void setDetails(String details) {
        this.details = details;
    }

    /** @return affected account number */
    public String getAccountNumber() {
        return accountNumber;
    }

    /** @param accountNumber affected account number */
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    /** @return risk flag */
    public String getFlag() {
        return flag;
    }

    /** @param flag risk flag */
    public void setFlag(String flag) {
        this.flag = flag;
    }

    /** @return timestamp of the event */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /** @param timestamp timestamp of the event */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AuditLog auditLog)) {
            return false;
        }
        return id == auditLog.id
                && Objects.equals(username, auditLog.username)
                && Objects.equals(action, auditLog.action)
                && Objects.equals(accountNumber, auditLog.accountNumber)
                && Objects.equals(timestamp, auditLog.timestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username, action, accountNumber, timestamp);
    }

    @Override
    public String toString() {
        return "AuditLog{id=" + id
                + ", username='" + username + '\''
                + ", action='" + action + '\''
                + ", accountNumber='" + accountNumber + '\''
                + ", flag='" + flag + '\''
                + ", timestamp=" + timestamp
                + '}';
    }
}
