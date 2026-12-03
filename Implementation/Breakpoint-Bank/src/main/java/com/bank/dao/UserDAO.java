package com.bank.dao;

import com.bank.model.Role;
import com.bank.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC Data Access Object for {@link User} credentials and lockout state.
 */
public class UserDAO {

    private final DBConnection dbConnection;

    /**
     * Constructs a UserDAO using the given connection manager.
     *
     * @param dbConnection connection manager
     */
    public UserDAO(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    /**
     * Inserts a new user using a fresh connection.
     *
     * @param user user to persist
     * @return persisted user with generated ID
     * @throws SQLException on database error
     */
    public User insert(User user) throws SQLException {
        try (Connection conn = dbConnection.getConnection()) {
            return insert(conn, user);
        }
    }

    /**
     * Inserts a new user within an existing JDBC connection.
     *
     * @param conn active JDBC connection
     * @param user user to persist
     * @return persisted user with generated ID
     * @throws SQLException on database error
     */
    public User insert(Connection conn, User user) throws SQLException {
        String sql = "INSERT INTO dbo.users (username, password_hash, role, customer_id, failed_attempts, locked) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPasswordHash());
            stmt.setString(3, user.getRole().name());
            if (user.getCustomerId() != null) {
                stmt.setInt(4, user.getCustomerId());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }
            stmt.setInt(5, user.getFailedAttempts());
            stmt.setBoolean(6, user.isLocked());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getInt(1));
                }
            }
            return user;
        }
    }

    /**
     * Finds a user by unique username.
     *
     * @param username login username
     * @return optional user
     * @throws SQLException on database error
     */
    public Optional<User> findByUsername(String username) throws SQLException {
        try (Connection conn = dbConnection.getConnection()) {
            return findByUsername(conn, username);
        }
    }

    /**
     * Finds a user by unique username using an existing connection.
     *
     * @param conn     active JDBC connection
     * @param username login username
     * @return optional user
     * @throws SQLException on database error
     */
    public Optional<User> findByUsername(Connection conn, String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, role, customer_id, failed_attempts, locked "
                + "FROM dbo.users WHERE username = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    /**
     * Checks whether a user is already linked to a customer within the current transaction.
     *
     * @param conn       active JDBC transaction connection
     * @param customerId customer identifier
     * @return true if a user is already linked to the customer
     * @throws SQLException on database error
     */
    public boolean hasCustomerUser(Connection conn, int customerId) throws SQLException {
        String sql = "SELECT TOP 1 1 FROM dbo.users WITH (UPDLOCK, HOLDLOCK, ROWLOCK) WHERE customer_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Updates a user's failed login attempts counter and lock status.
     *
     * @param username       target username
     * @param failedAttempts updated failed attempt count
     * @param locked         updated lock flag
     * @return true if a user row was updated
     * @throws SQLException on database error
     */
    public boolean updateLoginState(String username, int failedAttempts, boolean locked) throws SQLException {
        String sql = "UPDATE dbo.users SET failed_attempts = ?, locked = ? WHERE username = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, failedAttempts);
            stmt.setBoolean(2, locked);
            stmt.setString(3, username);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Retrieves all users ordered by ID.
     *
     * @return list of users
     * @throws SQLException on database error
     */
    public List<User> findAll() throws SQLException {
        String sql = "SELECT id, username, password_hash, role, customer_id, failed_attempts, locked "
                + "FROM dbo.users ORDER BY id";
        List<User> users = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
        }
        return users;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        int rawCustomerId = rs.getInt("customer_id");
        Integer customerId = rs.wasNull() ? null : rawCustomerId;
        return new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                Role.valueOf(rs.getString("role")),
                rs.getInt("failed_attempts"),
                rs.getBoolean("locked"),
                customerId);
    }
}
