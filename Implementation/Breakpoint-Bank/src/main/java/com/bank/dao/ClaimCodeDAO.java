package com.bank.dao;

import com.bank.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * JDBC Data Access Object for one-time bank-account claim codes.
 */
public class ClaimCodeDAO {

    /** Constructs a ClaimCodeDAO. */
    public ClaimCodeDAO() {
    }

    /**
     * Finds and locks an account row within the active transaction.
     *
     * @param conn          active JDBC transaction connection
     * @param accountNumber account identifier
     * @return account number and customer ID, if found
     * @throws SQLException on database error
     */
    public Optional<AccountClaim> findAccountForUpdate(Connection conn, String accountNumber) throws SQLException {
        String sql = "SELECT account_number, customer_id FROM dbo.accounts WITH (UPDLOCK, HOLDLOCK, ROWLOCK) "
                + "WHERE account_number = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new AccountClaim(rs.getString("account_number"), rs.getInt("customer_id")));
                }
                return Optional.empty();
            }
        }
    }

    /**
     * Finds and locks a customer row within the active transaction.
     *
     * @param conn       active JDBC transaction connection
     * @param customerId customer identifier
     * @return the locked customer, if found
     * @throws SQLException on database error
     */
    public Optional<Customer> lockCustomer(Connection conn, int customerId) throws SQLException {
        String sql = "SELECT id, name, phone FROM dbo.customers WITH (UPDLOCK, HOLDLOCK, ROWLOCK) WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Customer(rs.getInt("id"), rs.getString("name"), rs.getString("phone")));
                }
                return Optional.empty();
            }
        }
    }

    /**
     * Inserts a hashed claim code; the plaintext code is never persisted.
     *
     * @param conn          active JDBC transaction connection
     * @param codeHash      SHA-256 digest of the one-time code
     * @param accountNumber account being claimed
     * @param customerId    account owner customer identifier
     * @param expiresAt     code expiry time
     * @throws SQLException on database error
     */
    public void insert(Connection conn,
                       String codeHash,
                       String accountNumber,
                       int customerId,
                       LocalDateTime expiresAt) throws SQLException {
        String sql = "INSERT INTO dbo.claim_codes (code_hash, account_number, customer_id, expires_at) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codeHash);
            stmt.setString(2, accountNumber);
            stmt.setInt(3, customerId);
            stmt.setTimestamp(4, Timestamp.valueOf(expiresAt));
            stmt.executeUpdate();
        }
    }

    /**
     * Expires unused, unexpired claim codes for a customer without deleting their history.
     * Callers should hold the customer lock and use the same transaction for this operation
     * and the subsequent code insert so a failed insert can roll back the invalidation.
     *
     * @param conn       active JDBC transaction connection
     * @param customerId customer identifier
     * @param now        current application time, used as both the new expiry and cutoff
     * @return the number of claim codes invalidated
     * @throws SQLException on database error
     */
    public int invalidateActiveCodes(Connection conn, int customerId, LocalDateTime now) throws SQLException {
        String sql = "UPDATE dbo.claim_codes SET expires_at = ? "
                + "WHERE customer_id = ? AND claimed_at IS NULL AND expires_at > ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            Timestamp timestamp = Timestamp.valueOf(now);
            stmt.setTimestamp(1, timestamp);
            stmt.setInt(2, customerId);
            stmt.setTimestamp(3, timestamp);
            return stmt.executeUpdate();
        }
    }

    /**
     * Finds and locks a code row within the active transaction.
     *
     * @param conn     active JDBC transaction connection
     * @param codeHash SHA-256 digest of the submitted code
     * @return stored claim data, if found
     * @throws SQLException on database error
     */
    public Optional<StoredClaim> findByHashForUpdate(Connection conn, String codeHash) throws SQLException {
        String sql = "SELECT account_number, customer_id, expires_at, claimed_at "
                + "FROM dbo.claim_codes WITH (UPDLOCK, HOLDLOCK, ROWLOCK) WHERE code_hash = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codeHash);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Timestamp expiresAt = rs.getTimestamp("expires_at");
                    Timestamp claimedAt = rs.getTimestamp("claimed_at");
                    return Optional.of(new StoredClaim(
                            rs.getString("account_number"),
                            rs.getInt("customer_id"),
                            expiresAt != null ? expiresAt.toLocalDateTime() : null,
                            claimedAt != null ? claimedAt.toLocalDateTime() : null));
                }
                return Optional.empty();
            }
        }
    }

    /**
     * Marks a claim code as used only while it is still active and unused.
     *
     * @param conn     active JDBC transaction connection
     * @param codeHash SHA-256 digest of the submitted code
     * @param claimedAt redemption time
     * @return true if this call redeemed the code
     * @throws SQLException on database error
     */
    public boolean redeem(Connection conn, String codeHash, LocalDateTime claimedAt) throws SQLException {
        String sql = "UPDATE dbo.claim_codes SET claimed_at = ? "
                + "WHERE code_hash = ? AND claimed_at IS NULL AND expires_at > ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            Timestamp timestamp = Timestamp.valueOf(claimedAt);
            stmt.setTimestamp(1, timestamp);
            stmt.setString(2, codeHash);
            stmt.setTimestamp(3, timestamp);
            return stmt.executeUpdate() == 1;
        }
    }

    /** Account-to-customer relationship stored for issuance and redemption checks. */
    public record AccountClaim(String accountNumber, int customerId) {
    }

    /** Stored claim metadata; the raw code is deliberately not represented here. */
    public record StoredClaim(String accountNumber,
                              int customerId,
                              LocalDateTime expiresAt,
                              LocalDateTime claimedAt) {
    }
}
