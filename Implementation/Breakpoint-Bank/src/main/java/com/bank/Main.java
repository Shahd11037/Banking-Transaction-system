package com.bank;

import com.bank.dao.AccountDAO;
import com.bank.dao.AuditLogDAO;
import com.bank.dao.CustomerDAO;
import com.bank.dao.DBConnection;
import com.bank.dao.TransactionDAO;
import com.bank.dao.UserDAO;
import com.bank.exception.BankException;
import com.bank.service.AuditService;
import com.bank.service.AuthService;
import com.bank.service.BankService;
import com.bank.service.ExportService;
import com.bank.service.FraudDetectionService;
import com.bank.ui.ConsoleMenu;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

/**
 * Console application entry point for the Banking System.
 * Shares the exact same plain-Java services and SQL Server DAOs as the REST API.
 */
public final class Main {

    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    private Main() {
    }

    /**
     * Launches the interactive console banking menu.
     *
     * @param args CLI arguments
     */
    public static void main(String[] args) {
        DBConnection dbConnection = DBConnection.getInstance();
        CustomerDAO customerDAO = new CustomerDAO(dbConnection);
        AccountDAO accountDAO = new AccountDAO(dbConnection);
        TransactionDAO transactionDAO = new TransactionDAO(dbConnection);
        UserDAO userDAO = new UserDAO(dbConnection);
        AuditLogDAO auditLogDAO = new AuditLogDAO(dbConnection);

        AuditService auditService = new AuditService(auditLogDAO);
        BigDecimal fraudThreshold = new BigDecimal(
                dbConnection.getConfigValue("bank.fraud.threshold", "BANK_FRAUD_THRESHOLD", "10000.00"));
        BigDecimal fraudMultiplier = new BigDecimal(
                dbConnection.getConfigValue("bank.fraud.multiplier", "BANK_FRAUD_MULTIPLIER", "5.0"));
        int maxOpsPerMinute = Integer.parseInt(
                dbConnection.getConfigValue("bank.fraud.max-ops-per-minute", "BANK_FRAUD_MAX_OPS_PER_MINUTE", "5"));
        BigDecimal dailyLimit = new BigDecimal(
                dbConnection.getConfigValue("bank.daily.limit", "BANK_DAILY_LIMIT", "5000.00"));

        FraudDetectionService fraudService = new FraudDetectionService(
                auditService, fraudThreshold, fraudMultiplier, maxOpsPerMinute);
        BankService bankService = new BankService(
                dbConnection, customerDAO, accountDAO, transactionDAO, userDAO,
                auditService, fraudService, dailyLimit);
        AuthService authService = new AuthService(dbConnection, userDAO, customerDAO, auditService);
        ExportService exportService = new ExportService(bankService);

        try {
            bankService.loadCache();
        } catch (BankException ex) {
            LOGGER.error("Unable to load initial database cache: {}", ex.getMessage(), ex);
            System.out.println("Error: Could not connect to SQL Server database. Check DB_URL and DB_PASSWORD.");
            return;
        }

        ConsoleMenu menu = new ConsoleMenu(bankService, authService, auditService, exportService);
        menu.start();
    }
}
