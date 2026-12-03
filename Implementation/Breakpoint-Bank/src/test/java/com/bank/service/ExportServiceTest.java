package com.bank.service;

import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.SavingsAccount;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExportServiceTest {

    @Mock
    private BankService bankService;

    @TempDir
    Path tempDir;

    @Test
    void exportsCsvTxtAndPdfStatements() throws Exception {
        Customer owner = new Customer(1, "Alice, \"VIP\"", "01012345678");
        Account account = new SavingsAccount("ACC777", new BigDecimal("1500.00"), owner);
        List<Transaction> txs = List.of(
                new Transaction(1, TransactionType.DEPOSIT, new BigDecimal("1500.00"),
                        LocalDateTime.of(2026, 11, 1, 10, 30), "ACC777", null),
                new Transaction(2, TransactionType.TRANSFER, new BigDecimal("250.00"),
                        LocalDateTime.of(2026, 11, 2, 14, 15), "ACC777", "ACC888")
        );

        when(bankService.getHistory("ACC777")).thenReturn(txs);
        when(bankService.getAccount("ACC777")).thenReturn(account);

        ExportService exportService = new ExportService(bankService);

        Path csvPath = exportService.exportTransactionsToCsv("ACC777", tempDir.resolve("sub/tx.csv"));
        String csvContent = Files.readString(csvPath, StandardCharsets.UTF_8);
        assertTrue(csvContent.contains("ID,AccountNumber,Type,Amount,TargetAccount,Date"));
        assertTrue(csvContent.contains("ACC777,DEPOSIT,1500.00"));
        assertTrue(csvContent.contains("ACC777,TRANSFER,250.00,ACC888"));

        Path txtPath = exportService.exportTransactionsToTxt("ACC777", tempDir.resolve("sub/tx.txt"));
        String txtContent = Files.readString(txtPath, StandardCharsets.UTF_8);
        assertTrue(txtContent.contains("BANKING SYSTEM TRANSACTION REPORT (ACC777)"));
        assertTrue(txtContent.contains("1500.00"));

        Path pdfPath = exportService.exportStatementToPdf("ACC777", tempDir.resolve("sub/statement.pdf"));
        byte[] pdfBytes = Files.readAllBytes(pdfPath);
        assertTrue(pdfBytes.length > 500);
        assertEquals("%PDF", new String(pdfBytes, 0, 4, StandardCharsets.US_ASCII));
    }
}
