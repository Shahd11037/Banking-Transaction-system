package com.bank.ui;

import com.bank.exception.BankException;
import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.model.AuditLog;
import com.bank.model.Customer;
import com.bank.model.Role;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import com.bank.model.User;
import com.bank.service.AuditService;
import com.bank.service.AuthService;
import com.bank.service.BankService;
import com.bank.service.ExportService;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

/**
 * Interactive console menu UI for the Banking System.
 * Handles login/registration, all banking operations, exports, backups, and admin tools
 * with full input validation and exception recovery.
 */
public class ConsoleMenu {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int MONEY_SCALE = 2;

    private final BankService bankService;
    private final AuthService authService;
    private final AuditService auditService;
    private final ExportService exportService;
    private final Scanner scanner;
    private final PrintStream out;

    /**
     * Constructs a ConsoleMenu wired to standard input and output.
     *
     * @param bankService   core banking service
     * @param authService   authentication service
     * @param auditService  audit service
     * @param exportService export service
     */
    public ConsoleMenu(BankService bankService,
                       AuthService authService,
                       AuditService auditService,
                       ExportService exportService) {
        this(bankService, authService, auditService, exportService,
                new Scanner(System.in), System.out);
    }

    /**
     * Constructs a ConsoleMenu with custom input/output streams (supports automated testing).
     *
     * @param bankService   core banking service
     * @param authService   authentication service
     * @param auditService  audit service
     * @param exportService export service
     * @param scanner       input scanner
     * @param out           output stream
     */
    public ConsoleMenu(BankService bankService,
                       AuthService authService,
                       AuditService auditService,
                       ExportService exportService,
                       Scanner scanner,
                       PrintStream out) {
        this.bankService = Objects.requireNonNull(bankService);
        this.authService = Objects.requireNonNull(authService);
        this.auditService = Objects.requireNonNull(auditService);
        this.exportService = Objects.requireNonNull(exportService);
        this.scanner = Objects.requireNonNull(scanner);
        this.out = Objects.requireNonNull(out);
    }

    /**
     * Runs the login/registration loop followed by the main banking menu until the user exits.
     */
    public void start() {
        out.println("==================================================");
        out.println("          WELCOME TO THE BANKING SYSTEM           ");
        out.println("==================================================");

        User currentUser = authenticateLoop();
        if (currentUser == null) {
            out.println("Goodbye.");
            return;
        }

        mainMenuLoop(currentUser);
        out.println("Thank you for using the Banking System. Goodbye!");
    }

    private User authenticateLoop() {
        while (true) {
            out.println();
            out.println("1. Login");
            out.println("2. Register New Customer");
            out.println("0. Exit");
            int choice = readInt("Select option: ");
            switch (choice) {
                case 0 -> {
                    return null;
                }
                case 1 -> {
                    String username = readNonBlank("Username: ");
                    String password = readNonBlank("Password: ");
                    try {
                        User user = authService.login(username, password);
                        out.println("Logged in as " + user.getUsername() + " (" + user.getRole() + ")");
                        return user;
                    } catch (BankException ex) {
                        out.println("Login error: " + ex.getMessage());
                    }
                }
                case 2 -> handleRegister();
                default -> out.println("Invalid option. Please choose 0, 1, or 2.");
            }
        }
    }

    private void handleRegister() {
        String username = readNonBlank("Choose username: ");
        String password = readNonBlank("Choose password (min 6 chars): ");
        String name = readNonBlank("Full name: ");
        String phone = readNonBlank("Phone number: ");
        try {
            User registered = authService.registerCustomer(username, password, name, phone);
            out.println("Registration successful! Customer ID: " + registered.getCustomerId()
                    + ". You may now log in.");
        } catch (BankException | IllegalArgumentException ex) {
            out.println("Registration failed: " + ex.getMessage());
        }
    }

    private void mainMenuLoop(User currentUser) {
        boolean running = true;
        while (running) {
            printMenu(currentUser);
            int choice = readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1 -> handleCreateAccount(currentUser);
                    case 2 -> handleDeposit(currentUser);
                    case 3 -> handleWithdraw(currentUser);
                    case 4 -> handleTransfer(currentUser);
                    case 5 -> handleStatement(currentUser);
                    case 6 -> handleExport(currentUser);
                    case 7 -> handleBackup(currentUser);
                    case 8 -> handleAdminMenu(currentUser);
                    case 0 -> running = false;
                    default -> out.println("Unknown menu option. Please try again.");
                }
            } catch (BankException | SecurityException | IllegalArgumentException ex) {
                out.println("Operation failed: " + ex.getMessage());
            } catch (SQLException ex) {
                out.println("Database error: " + ex.getMessage());
            }
        }
    }

    private void printMenu(User user) {
        out.println();
        out.println("---------------- MAIN MENU (" + user.getUsername() + ") ----------------");
        out.println("1. Create Account");
        out.println("2. Deposit");
        out.println("3. Withdraw");
        out.println("4. Transfer");
        out.println("5. Account Statement (with optional filters)");
        out.println("6. Export Statement (CSV / TXT / PDF)");
        out.println("7. Backup Transactions");
        if (user.getRole() == Role.ADMIN) {
            out.println("8. [Admin] View Audit Log / Unlock User / Apply Monthly Interest");
        }
        out.println("0. Exit");
    }

    private void handleCreateAccount(User user) throws BankException {
        AccountType type = readAccountType();
        BigDecimal initial = readMoney("Initial deposit amount (>= 0): ");
        Account created;
        if (user.getRole() == Role.ADMIN) {
            out.print("Owner username (Enter to create a new customer): ");
            String ownerUsername = scanner.nextLine().trim();
            if (!ownerUsername.isEmpty()) {
                created = bankService.createAccount(
                        null, type, initial, user.getUsername(), Role.ADMIN, ownerUsername);
            } else {
                String name = readNonBlank("Customer name: ");
                String phone = readNonBlank("Customer phone: ");
                created = bankService.createAccount(
                        new Customer(name, phone), type, initial, user.getUsername(), Role.ADMIN, null);
            }
        } else {
            Customer owner = new Customer(
                    user.getCustomerId() != null ? user.getCustomerId() : 0,
                    user.getUsername(),
                    "N/A");
            created = bankService.createAccount(
                    owner, type, initial, user.getUsername(), Role.CUSTOMER, null);
        }
        out.printf("Created %s account %s with balance $%s%n",
                created.getType(), created.getAccountNumber(), formatMoney(created.getBalance()));
    }

    private void handleDeposit(User user) throws BankException {
        String accNum = readNonBlank("Account number: ");
        Account account = bankService.getAccount(accNum);
        authService.verifyAccountOwnership(user, account);
        BigDecimal amount = readMoney("Deposit amount: ");
        Account updated = bankService.deposit(accNum, amount, user.getUsername());
        out.printf("Deposit successful. New balance for %s: $%s%n",
                updated.getAccountNumber(), formatMoney(updated.getBalance()));
    }

    private void handleWithdraw(User user) throws BankException {
        String accNum = readNonBlank("Account number: ");
        Account account = bankService.getAccount(accNum);
        authService.verifyAccountOwnership(user, account);
        BigDecimal amount = readMoney("Withdraw amount: ");
        Account updated = bankService.withdraw(accNum, amount, user.getUsername());
        out.printf("Withdrawal successful. New balance for %s: $%s%n",
                updated.getAccountNumber(), formatMoney(updated.getBalance()));
    }

    private void handleTransfer(User user) throws BankException {
        String fromAcc = readNonBlank("Source account number: ");
        Account source = bankService.getAccount(fromAcc);
        authService.verifyAccountOwnership(user, source);
        String toAcc = readNonBlank("Destination account number: ");
        BigDecimal amount = readMoney("Transfer amount: ");
        bankService.transfer(fromAcc, toAcc, amount, user.getUsername());
        out.printf("Transfer of $%s from %s to %s completed.%n",
                formatMoney(amount), fromAcc, toAcc);
    }

    private void handleStatement(User user) throws BankException {
        String accNum = readNonBlank("Account number: ");
        Account account = bankService.getAccount(accNum);
        authService.verifyAccountOwnership(user, account);

        LocalDateTime from = readOptionalDate("From date (yyyy-MM-dd, Enter to skip): ", true);
        LocalDateTime to = readOptionalDate("To date (yyyy-MM-dd, Enter to skip): ", false);
        TransactionType type = readOptionalTxType();

        List<Transaction> txs = bankService.getHistory(accNum, from, to, type, null, null);
        out.printf("Statement for %s (%s) | Balance: $%s%n",
                account.getAccountNumber(), account.getType(), formatMoney(account.getBalance()));
        printTransactionsTable(txs);
    }

    private void handleExport(User user) throws BankException {
        String accNum = readNonBlank("Account number: ");
        Account account = bankService.getAccount(accNum);
        authService.verifyAccountOwnership(user, account);

        out.println("Format: 1) CSV  2) TXT  3) PDF");
        int fmt = readInt("Select export format: ");
        Path exported = switch (fmt) {
            case 1 -> exportService.exportTransactionsToCsv(
                    accNum, ExportService.DEFAULT_EXPORT_DIR.resolve("statement_" + accNum + ".csv"));
            case 2 -> exportService.exportTransactionsToTxt(
                    accNum, ExportService.DEFAULT_EXPORT_DIR.resolve("statement_" + accNum + ".txt"));
            case 3 -> exportService.exportStatementToPdf(
                    accNum, ExportService.DEFAULT_EXPORT_DIR.resolve("statement_" + accNum + ".pdf"));
            default -> throw new IllegalArgumentException("Invalid export format selection");
        };
        out.println("Exported statement to: " + exported.toAbsolutePath());
    }

    private void handleBackup(User user) throws BankException {
        if (user.getRole() == Role.ADMIN) {
            Path csv = exportService.exportTransactionsToCsv(null,
                    ExportService.DEFAULT_EXPORT_DIR.resolve("transactions.csv"));
            Path txt = exportService.exportTransactionsToTxt(null,
                    ExportService.DEFAULT_EXPORT_DIR.resolve("transactions.txt"));
            out.println("Full backup created: " + csv + " and " + txt);
        } else {
            List<Account> own = bankService.getAccountsByCustomerId(user.getCustomerId());
            if (own.isEmpty()) {
                out.println("No accounts found to back up.");
                return;
            }
            for (Account acc : own) {
                Path p = exportService.exportTransactionsToCsv(acc.getAccountNumber(),
                        ExportService.DEFAULT_EXPORT_DIR.resolve("backup_" + acc.getAccountNumber() + ".csv"));
                out.println("Backed up " + acc.getAccountNumber() + " to " + p);
            }
        }
    }

    private void handleAdminMenu(User user) throws BankException, SQLException {
        if (user.getRole() != Role.ADMIN) {
            out.println("Access denied: ADMIN role required.");
            return;
        }
        out.println("Admin Actions: 1) View Audit Log  2) Unlock User  3) Apply Monthly Interest & Fees");
        int sub = readInt("Select admin action: ");
        switch (sub) {
            case 1 -> printAuditLogs(auditService.getAllLogs());
            case 2 -> {
                String target = readNonBlank("Username to unlock: ");
                authService.unlockUser(target, user.getUsername());
                out.println("User '" + target + "' has been unlocked.");
            }
            case 3 -> {
                Map<String, BigDecimal> results = bankService.applyMonthlyInterestAndFees(user.getUsername());
                out.println("Applied monthly adjustments to " + results.size() + " accounts:");
                results.forEach((acc, adj) -> out.printf("  %s -> %s%n", acc, formatMoney(adj)));
            }
            default -> out.println("Invalid admin option.");
        }
    }

    private void printTransactionsTable(List<Transaction> txs) {
        String line = "+--------+----------+--------------+----------------+---------------------+";
        out.println(line);
        out.printf("| %-6s | %-8s | %12s | %-14s | %-19s |%n",
                "ID", "TYPE", "AMOUNT ($)", "TARGET", "DATE");
        out.println(line);
        if (txs.isEmpty()) {
            out.println("| No transactions match the selected criteria.                              |");
        } else {
            for (Transaction tx : txs) {
                out.printf("| %-6d | %-8s | %12s | %-14s | %-19s |%n",
                        tx.getId(),
                        tx.getType(),
                        formatMoney(tx.getAmount()),
                        tx.getTargetAccountNumber() != null ? tx.getTargetAccountNumber() : "-",
                        tx.getDate() != null ? TS_FORMAT.format(tx.getDate()) : "");
            }
        }
        out.println(line);
    }

    private void printAuditLogs(List<AuditLog> logs) {
        String line = "+------+------------+----------------------+------------+----------------+---------------------+";
        out.println(line);
        out.printf("| %-4s | %-10s | %-20s | %-10s | %-14s | %-19s |%n",
                "ID", "USER", "ACTION", "FLAG", "ACCOUNT", "TIMESTAMP");
        out.println(line);
        for (AuditLog log : logs) {
            out.printf("| %-4d | %-10s | %-20s | %-10s | %-14s | %-19s |%n",
                    log.getId(),
                    truncate(log.getUsername(), 10),
                    truncate(log.getAction(), 20),
                    truncate(log.getFlag(), 10),
                    truncate(log.getAccountNumber() != null ? log.getAccountNumber() : "-", 14),
                    log.getTimestamp() != null ? TS_FORMAT.format(log.getTimestamp()) : "");
        }
        out.println(line);
    }

    private int readInt(String prompt) {
        while (true) {
            out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException ex) {
                out.println("Invalid integer input. Please try again.");
            }
        }
    }

    private BigDecimal readMoney(String prompt) {
        while (true) {
            out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return new BigDecimal(line).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
            } catch (NumberFormatException | ArithmeticException ex) {
                out.println("Invalid monetary amount. Enter a numeric value (e.g., 150.00).");
            }
        }
    }

    private String readNonBlank(String prompt) {
        while (true) {
            out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            out.println("Input cannot be blank.");
        }
    }

    private AccountType readAccountType() {
        while (true) {
            out.print("Account type (1=SAVINGS, 2=CHECKING): ");
            String line = scanner.nextLine().trim().toUpperCase();
            if ("1".equals(line) || "SAVINGS".equals(line)) {
                return AccountType.SAVINGS;
            }
            if ("2".equals(line) || "CHECKING".equals(line)) {
                return AccountType.CHECKING;
            }
            out.println("Invalid account type. Enter 1 (SAVINGS) or 2 (CHECKING).");
        }
    }

    private LocalDateTime readOptionalDate(String prompt, boolean startOfDay) {
        while (true) {
            out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return null;
            }
            try {
                LocalDate date = LocalDate.parse(line, DATE_FORMAT);
                return startOfDay ? date.atStartOfDay() : date.atTime(23, 59, 59);
            } catch (DateTimeParseException ex) {
                out.println("Invalid date format. Use yyyy-MM-dd or press Enter to skip.");
            }
        }
    }

    private TransactionType readOptionalTxType() {
        while (true) {
            out.print("Filter by type (DEPOSIT / WITHDRAW / TRANSFER, Enter to skip): ");
            String line = scanner.nextLine().trim().toUpperCase();
            if (line.isEmpty()) {
                return null;
            }
            try {
                return TransactionType.valueOf(line);
            } catch (IllegalArgumentException ex) {
                out.println("Invalid transaction type.");
            }
        }
    }

    private String formatMoney(BigDecimal amount) {
        return amount != null
                ? amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP).toPlainString()
                : "0.00";
    }

    private String truncate(String val, int maxLen) {
        if (val == null) {
            return "";
        }
        return val.length() <= maxLen ? val : val.substring(0, maxLen);
    }
}
