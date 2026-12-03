package com.bank.dao;

import com.bank.model.Role;
import com.bank.security.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Singleton JDBC connection manager for Microsoft SQL Server.
 * Loads configuration from {@code application.properties} with environment variable
 * and {@code .env} overrides, initializes {@code schema.sql}, and seeds the default ADMIN user.
 */
public class DBConnection {

    private static final Logger LOGGER = LoggerFactory.getLogger(DBConnection.class);
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\$\\{([^}:]+)(?::([^}]*))?}");
    private static final String DEFAULT_ADMIN_USERNAME = "admin";

    private static volatile DBConnection instance;

    private final String url;
    private final String username;
    private final String password;
    private final Properties appProperties;
    private volatile boolean initialized;

    /**
     * Private constructor loading configuration from classpath and environment.
     */
    private DBConnection() {
        this.appProperties = loadProperties();
        Map<String, String> dotEnv = loadDotEnv();
        this.url = resolveConfig("db.url", "DB_URL",
                "jdbc:sqlserver://localhost:1433;databaseName=BankDB;encrypt=true;trustServerCertificate=true", dotEnv);
        this.username = resolveConfig("db.username", "DB_USERNAME", "sa", dotEnv);
        this.password = resolveConfig("db.password", "DB_PASSWORD", "", dotEnv);
    }

    /**
     * Constructor used for isolated test database connections (e.g. {@code BankDB_Test}).
     *
     * @param url      JDBC URL
     * @param username database username
     * @param password database password
     */
    public DBConnection(String url, String username, String password) {
        this.appProperties = loadProperties();
        this.url = url;
        this.username = username;
        this.password = password;
    }

    /**
     * Returns the singleton {@link DBConnection} instance.
     *
     * @return singleton instance
     */
    public static DBConnection getInstance() {
        if (instance == null) {
            synchronized (DBConnection.class) {
                if (instance == null) {
                    instance = new DBConnection();
                }
            }
        }
        return instance;
    }

    /**
     * Opens a new JDBC connection and ensures the database schema and default admin are initialized.
     *
     * @return open JDBC {@link Connection}
     * @throws SQLException if connection or schema initialization fails
     */
    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(url, username, password);
        if (!initialized) {
            synchronized (this) {
                if (!initialized) {
                    runSchemaScript(connection);
                    seedDefaultAdmin(connection);
                    initialized = true;
                }
            }
        }
        return connection;
    }

    /**
     * Opens a raw JDBC connection without running schema initialization (useful when creating a test DB).
     *
     * @return raw JDBC {@link Connection}
     * @throws SQLException if connection fails
     */
    public Connection getRawConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Resolves a configuration property from system properties, environment variables,
     * {@code .env} file, or {@code application.properties}.
     *
     * @param propKey      key in application.properties
     * @param envKey       environment variable name
     * @param defaultValue fallback value
     * @return resolved configuration value
     */
    public String getConfigValue(String propKey, String envKey, String defaultValue) {
        return resolveConfig(propKey, envKey, defaultValue, loadDotEnv());
    }

    /**
     * Executes {@code schema.sql} from the classpath against the provided connection,
     * splitting batches on T-SQL {@code GO} delimiters.
     *
     * @param connection active SQL Server connection
     * @throws SQLException if any DDL statement fails
     */
    public void runSchemaScript(Connection connection) throws SQLException {
        String script = readClasspathResource("schema.sql");
        if (script == null || script.isBlank()) {
            LOGGER.warn("schema.sql resource not found or empty; skipping schema initialization");
            return;
        }
        String[] batches = script.split("(?im)^\\s*GO\\s*;?\\s*$");
        try (Statement stmt = connection.createStatement()) {
            for (String batch : batches) {
                String trimmed = batch.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        }
        LOGGER.info("Database schema verified/initialized successfully");
    }

    private void seedDefaultAdmin(Connection connection) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM dbo.users WHERE username = ?";
        try (PreparedStatement checkStmt = connection.prepareStatement(checkSql)) {
            checkStmt.setString(1, DEFAULT_ADMIN_USERNAME);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return;
                }
            }
        }
        String adminSeedKey = getConfigValue("admin.seed.key", "ADMIN_SEED_KEY", null);
        if (adminSeedKey == null || adminSeedKey.isBlank()) {
            throw new SQLException("ADMIN_SEED_KEY is required to create the default Admin account.");
        }

        String insertSql = "INSERT INTO dbo.users (username, password_hash, role, customer_id, failed_attempts, locked) "
                + "VALUES (?, ?, ?, NULL, 0, 0)";
        try (PreparedStatement insertStmt = connection.prepareStatement(insertSql)) {
            insertStmt.setString(1, DEFAULT_ADMIN_USERNAME);
            insertStmt.setString(2, PasswordUtil.hash(adminSeedKey));
            insertStmt.setString(3, Role.ADMIN.name());
            insertStmt.executeUpdate();
            LOGGER.info("Seeded default ADMIN user '{}'", DEFAULT_ADMIN_USERNAME);
        }
    }

    private String resolveConfig(String propKey, String envKey, String defaultValue, Map<String, String> dotEnv) {
        String sysProp = System.getProperty(propKey);
        if (sysProp != null && !sysProp.isBlank()) {
            return sysProp;
        }
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal;
        }
        if (dotEnv.containsKey(envKey) && !dotEnv.get(envKey).isBlank()) {
            return dotEnv.get(envKey);
        }
        String rawProp = appProperties.getProperty(propKey);
        if (rawProp == null) {
            return defaultValue;
        }
        return resolvePlaceholders(rawProp, dotEnv, defaultValue);
    }

    private String resolvePlaceholders(String value, Map<String, String> dotEnv, String defaultValue) {
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(value);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String key = matcher.group(1);
            String fallback = matcher.group(2) != null ? matcher.group(2) : "";
            String resolved = System.getProperty(key);
            if (resolved == null) {
                resolved = System.getenv(key);
            }
            if (resolved == null) {
                resolved = dotEnv.get(key);
            }
            if (resolved == null) {
                resolved = fallback;
            }
            matcher.appendReplacement(sb, Matcher.quoteReplacement(resolved));
        }
        matcher.appendTail(sb);
        String result = sb.toString();
        return result.isBlank() ? defaultValue : result;
    }

    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException ex) {
            LOGGER.warn("Could not load application.properties: {}", ex.getMessage());
        }
        return props;
    }

    private Map<String, String> loadDotEnv() {
        Map<String, String> map = new HashMap<>();
        Path envPath = Path.of(".env");
        if (!Files.isRegularFile(envPath)) {
            return map;
        }
        try {
            for (String line : Files.readAllLines(envPath, StandardCharsets.UTF_8)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                int idx = trimmed.indexOf('=');
                if (idx > 0) {
                    String k = trimmed.substring(0, idx).trim();
                    String v = trimmed.substring(idx + 1).trim();
                    map.put(k, v);
                }
            }
        } catch (IOException ex) {
            LOGGER.warn("Could not read .env file: {}", ex.getMessage());
        }
        return map;
    }

    private String readClasspathResource(String resourceName) {
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (in == null) {
                return null;
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append(System.lineSeparator());
                }
                return sb.toString();
            }
        } catch (IOException ex) {
            LOGGER.error("Failed reading resource {}: {}", resourceName, ex.getMessage());
            return null;
        }
    }
}

