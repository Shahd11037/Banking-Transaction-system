package com.bank.ui;

import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.model.AuditLog;
import com.bank.model.Customer;
import com.bank.model.Role;
import com.bank.model.SavingsAccount;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import com.bank.model.User;
import com.bank.service.AuditService;
import com.bank.service.AuthService;
import com.bank.service.BankService;
import com.bank.service.ExportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsoleMenuTest {

    @Mock
    private BankService bankService;
    @Mock
    private AuthService authService;
    @Mock
    private AuditService auditService;
    @Mock
    private ExportService exportService;

    @TempDir
    Path tempDir;

    @Test
    void adminWalksThroughAllMenuOptionsSafely() throws Exception {
        User admin = new User(1, "admin", "hash", Role.ADMIN, 0, false, null);
        Customer owner = new Customer(1, "Alice", "0101234");
        Account acc = new SavingsAccount("ACC100", new BigDecimal("500.00"), owner);

        when(authService.login("admin", "Admin@123")).thenReturn(admin);
        when(bankService.createAccount(
                isNull(), eq(AccountType.SAVINGS), eq(new BigDecimal("500.00")),
                eq("admin"), eq(Role.ADMIN), eq("alice")))
                .thenReturn(acc);
        when(bankService.getAccount("ACC100")).thenReturn(acc);
        when(bankService.deposit("ACC100", new BigDecimal("100.00"), "admin")).thenReturn(acc);
        when(bankService.withdraw("ACC100", new BigDecimal("50.00"), "admin")).thenReturn(acc);
        when(bankService.getHistory(eq("ACC100"), isNull(), isNull(), isNull(), isNull(), isNull()))
                .thenReturn(List.of(new Transaction(1, TransactionType.DEPOSIT, new BigDecimal("100.00"),
                        LocalDateTime.now(), "ACC100")));
        when(exportService.exportTransactionsToCsv(any(), any())).thenReturn(tempDir.resolve("out.csv"));
        when(exportService.exportTransactionsToTxt(any(), any())).thenReturn(tempDir.resolve("out.txt"));
        when(auditService.getAllLogs()).thenReturn(List.of(
                new AuditLog(1, "admin", "LOGIN", "ok", null, "NORMAL", LocalDateTime.now())));
        when(bankService.applyMonthlyInterestAndFees("admin"))
                .thenReturn(Map.of("ACC100", new BigDecimal("1.25")));

        String script = String.join("\n",
                "1", "admin", "Admin@123",              // Login
                "1", "1", "500", "alice",               // 1. Create savings account linked to owner username
                "2", "ACC100", "bad", "100",            // 2. Deposit (with invalid numeric recovery)
                "3", "ACC100", "50",                    // 3. Withdraw
                "4", "ACC100", "ACC200", "25",          // 4. Transfer
                "5", "ACC100", "", "", "",              // 5. Statement
                "6", "ACC100", "1",                     // 6. Export CSV
                "7",                                    // 7. Backup
                "8", "1",                               // 8a. Audit Log
                "8", "2", "bob",                        // 8b. Unlock User
                "8", "3",                               // 8c. Apply Monthly Interest
                "0"                                     // Exit
        ) + "\n";

        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ConsoleMenu menu = new ConsoleMenu(
                bankService, authService, auditService, exportService,
                new Scanner(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8))),
                new PrintStream(outBytes, true, StandardCharsets.UTF_8));

        menu.start();

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Logged in as admin"));
        assertTrue(output.contains("Created SAVINGS account ACC100"));
        assertTrue(output.contains("Invalid monetary amount"));
        assertTrue(output.contains("Transfer of $25.00 from ACC100 to ACC200 completed"));
        assertTrue(output.contains("Applied monthly adjustments"));
        verify(authService).unlockUser("bob", "admin");
    }

    @Test
    void customerRegisterBackupAndTxtPdfExportWork() throws Exception {
        User customerUser = new User(2, "hana", "hash", Role.CUSTOMER, 0, false, 8);
        Customer owner = new Customer(8, "Hana", "010999");
        Account acc = new SavingsAccount("ACC800", new BigDecimal("300.00"), owner);

        when(authService.registerCustomer("hana", "Secret@1", "Hana", "010999")).thenReturn(customerUser);
        when(authService.login("hana", "Secret@1")).thenReturn(customerUser);
        when(bankService.getAccount("ACC800")).thenReturn(acc);
        when(bankService.getAccountsByCustomerId(8)).thenReturn(List.of(acc));
        when(exportService.exportTransactionsToTxt(eq("ACC800"), any())).thenReturn(tempDir.resolve("out.txt"));
        when(exportService.exportStatementToPdf(eq("ACC800"), any())).thenReturn(tempDir.resolve("out.pdf"));
        when(exportService.exportTransactionsToCsv(eq("ACC800"), any())).thenReturn(tempDir.resolve("bkp.csv"));

        String script = String.join("\n",
                "2", "hana", "Secret@1", "Hana", "010999",
                "1", "hana", "Secret@1",
                "6", "ACC800", "2",
                "6", "ACC800", "3",
                "7",
                "0"
        ) + "\n";

        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ConsoleMenu menu = new ConsoleMenu(
                bankService, authService, auditService, exportService,
                new Scanner(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8))),
                new PrintStream(outBytes, true, StandardCharsets.UTF_8));

        menu.start();

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Registration successful"));
        assertTrue(output.contains("Backed up ACC800"));
        verify(exportService).exportTransactionsToTxt(eq("ACC800"), any());
        verify(exportService).exportStatementToPdf(eq("ACC800"), any());
    }
}
