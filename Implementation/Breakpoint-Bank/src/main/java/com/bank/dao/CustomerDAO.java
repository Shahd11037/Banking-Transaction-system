package com.bank.dao;

import com.bank.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC Data Access Object for {@link Customer} records.
 */
public class CustomerDAO {

    private final DBConnection dbConnection;

    /**
     * Constructs a CustomerDAO using the given connection manager.
     *
     * @param dbConnection connection manager
     */
    public CustomerDAO(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    /**
     * Inserts a new customer using a fresh connection and populates its generated ID.
     *
     * @param customer customer to insert
     * @return inserted customer with generated ID
     * @throws SQLException on database error
     */
    public Customer insert(Customer customer) throws SQLException {
        try (Connection conn = dbConnection.getConnection()) {
            return insert(conn, customer);
        }
    }

    /**
     * Inserts a new customer within an existing JDBC connection/transaction.
     *
     * @param conn     active JDBC connection
     * @param customer customer to insert
     * @return inserted customer with generated ID
     * @throws SQLException on database error
     */
    public Customer insert(Connection conn, Customer customer) throws SQLException {
        String sql = "INSERT INTO dbo.customers (name, phone) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getPhone());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    customer.setId(keys.getInt(1));
                }
            }
            return customer;
        }
    }

    /**
     * Updates an existing customer's name and phone number.
     *
     * @param customer customer with updated fields
     * @return true if a row was updated
     * @throws SQLException on database error
     */
    public boolean update(Customer customer) throws SQLException {
        try (Connection conn = dbConnection.getConnection()) {
            return update(conn, customer);
        }
    }

    /**
     * Updates an existing customer within an existing JDBC connection.
     *
     * @param conn     active JDBC connection
     * @param customer customer with updated fields
     * @return true if a row was updated
     * @throws SQLException on database error
     */
    public boolean update(Connection conn, Customer customer) throws SQLException {
        String sql = "UPDATE dbo.customers SET name = ?, phone = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getPhone());
            stmt.setInt(3, customer.getId());
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Finds a customer by primary key ID.
     *
     * @param id customer ID
     * @return optional containing the customer if found
     * @throws SQLException on database error
     */
    public Optional<Customer> findById(int id) throws SQLException {
        try (Connection conn = dbConnection.getConnection()) {
            return findById(conn, id);
        }
    }

    /**
     * Finds a customer by primary key ID using an existing JDBC connection.
     *
     * @param conn active JDBC connection
     * @param id   customer ID
     * @return optional containing the customer if found
     * @throws SQLException on database error
     */
    public Optional<Customer> findById(Connection conn, int id) throws SQLException {
        String sql = "SELECT id, name, phone FROM dbo.customers WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    /**
     * Retrieves all customers ordered by ID.
     *
     * @return list of all customers
     * @throws SQLException on database error
     */
    public List<Customer> findAll() throws SQLException {
        String sql = "SELECT id, name, phone FROM dbo.customers ORDER BY id";
        List<Customer> customers = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                customers.add(mapRow(rs));
            }
        }
        return customers;
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("phone"));
    }
}
