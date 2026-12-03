package com.bank.service;

import com.bank.exception.BankException;
import com.bank.model.Account;
import com.bank.model.Transaction;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Color;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * Exports transaction histories and account statements to CSV, formatted TXT, and OpenPDF documents.
 */
public class ExportService {

    /** Default output directory for generated exports. */
    public static final Path DEFAULT_EXPORT_DIR = Path.of("exports");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int MONEY_SCALE = 2;

    private static final Logger LOGGER = LoggerFactory.getLogger(ExportService.class);

    private final BankService bankService;

    /**
     * Constructs an ExportService backed by {@link BankService}.
     *
     * @param bankService core banking service
     */
    public ExportService(BankService bankService) {
        this.bankService = Objects.requireNonNull(bankService, "bankService must not be null");
    }

    /**
     * Exports transactions for a specific account (or all accounts when {@code accountNumber} is null/blank)
     * to a UTF-8 CSV file.
     *
     * @param accountNumber optional account number (null/blank exports all transactions)
     * @param outputPath    destination file path (defaults to {@code exports/transactions.csv} if null)
     * @return written file path
     * @throws BankException on data lookup or I/O failure
     */
    public Path exportTransactionsToCsv(String accountNumber, Path outputPath) throws BankException {
        List<Transaction> transactions = fetchTransactions(accountNumber);
        Path target = outputPath != null ? outputPath : DEFAULT_EXPORT_DIR.resolve("transactions.csv");
        return writeTransactionsCsv(transactions, target);
    }

    /**
     * Writes the provided transactions list to a UTF-8 CSV file with proper RFC-4180 escaping.
     *
     * @param transactions list of transactions
     * @param outputPath   destination file path
     * @return written file path
     * @throws BankException on I/O failure
     */
    public Path writeTransactionsCsv(List<Transaction> transactions, Path outputPath) throws BankException {
        ensureParentDirectory(outputPath);
        try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            writer.write("ID,AccountNumber,Type,Amount,TargetAccount,Date");
            writer.newLine();
            for (Transaction tx : transactions) {
                String line = String.join(",",
                        String.valueOf(tx.getId()),
                        escapeCsv(tx.getAccountNumber()),
                        escapeCsv(tx.getType() != null ? tx.getType().name() : ""),
                        formatMoney(tx.getAmount()),
                        escapeCsv(tx.getTargetAccountNumber()),
                        escapeCsv(formatDate(tx.getDate())));
                writer.write(line);
                writer.newLine();
            }
            LOGGER.info("Exported {} transactions to CSV: {}", transactions.size(), outputPath);
            return outputPath;
        } catch (IOException ex) {
            throw new BankException("Failed to write CSV export to " + outputPath, ex);
        }
    }

    /**
     * Exports transactions for a specific account (or all accounts) to a readable UTF-8 text table.
     *
     * @param accountNumber optional account number (null/blank exports all)
     * @param outputPath    destination file path (defaults to {@code exports/transactions.txt} if null)
     * @return written file path
     * @throws BankException on data lookup or I/O failure
     */
    public Path exportTransactionsToTxt(String accountNumber, Path outputPath) throws BankException {
        List<Transaction> transactions = fetchTransactions(accountNumber);
        Path target = outputPath != null ? outputPath : DEFAULT_EXPORT_DIR.resolve("transactions.txt");
        return writeTransactionsTxt(accountNumber, transactions, target);
    }

    /**
     * Writes the provided transactions list into a formatted UTF-8 text table.
     *
     * @param scopeLabel   header scope label (account number or ALL)
     * @param transactions list of transactions
     * @param outputPath   destination file path
     * @return written file path
     * @throws BankException on I/O failure
     */
    public Path writeTransactionsTxt(String scopeLabel,
                                     List<Transaction> transactions,
                                     Path outputPath) throws BankException {
        ensureParentDirectory(outputPath);
        String label = (scopeLabel == null || scopeLabel.isBlank()) ? "ALL ACCOUNTS" : scopeLabel;
        String separator = "+--------+----------------+----------+--------------+----------------+---------------------+";
        try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            writer.write("BANKING SYSTEM TRANSACTION REPORT (" + label + ")");
            writer.newLine();
            writer.write("Generated: " + formatDate(LocalDateTime.now()));
            writer.newLine();
            writer.write(separator);
            writer.newLine();
            writer.write(String.format("| %-6s | %-14s | %-8s | %12s | %-14s | %-19s |",
                    "ID", "ACCOUNT", "TYPE", "AMOUNT", "TARGET", "DATE"));
            writer.newLine();
            writer.write(separator);
            writer.newLine();

            for (Transaction tx : transactions) {
                writer.write(String.format("| %-6d | %-14s | %-8s | %12s | %-14s | %-19s |",
                        tx.getId(),
                        safeStr(tx.getAccountNumber()),
                        tx.getType() != null ? tx.getType().name() : "",
                        formatMoney(tx.getAmount()),
                        safeStr(tx.getTargetAccountNumber() != null ? tx.getTargetAccountNumber() : "-"),
                        formatDate(tx.getDate())));
                writer.newLine();
            }
            writer.write(separator);
            writer.newLine();
            LOGGER.info("Exported {} transactions to TXT: {}", transactions.size(), outputPath);
            return outputPath;
        } catch (IOException ex) {
            throw new BankException("Failed to write TXT export to " + outputPath, ex);
        }
    }

    /**
     * Exports a formatted PDF account statement to disk using OpenPDF.
     *
     * @param accountNumber target account number
     * @param outputPath    destination PDF path (defaults to {@code exports/statement_<account>.pdf} if null)
     * @return written PDF path
     * @throws BankException on lookup or PDF generation error
     */
    public Path exportStatementToPdf(String accountNumber, Path outputPath) throws BankException {
        Path target = outputPath != null
                ? outputPath
                : DEFAULT_EXPORT_DIR.resolve("statement_" + accountNumber + ".pdf");
        ensureParentDirectory(target);
        byte[] pdfBytes = exportStatementToPdfBytes(accountNumber);
        try {
            Files.write(target, pdfBytes);
            LOGGER.info("Exported PDF statement for account {} to {}", accountNumber, target);
            return target;
        } catch (IOException ex) {
            throw new BankException("Failed to write PDF statement to " + target, ex);
        }
    }

    /**
     * Generates a PDF statement in memory for REST downloads.
     *
     * @param accountNumber target account number
     * @return PDF byte payload
     * @throws BankException on lookup or PDF generation error
     */
    public byte[] exportStatementToPdfBytes(String accountNumber) throws BankException {
        Account account = bankService.getAccount(accountNumber);
        List<Transaction> transactions = bankService.getHistory(accountNumber);
        return renderStatementPdf(account, transactions);
    }

    /**
     * Renders a PDF statement using OpenPDF from domain objects.
     *
     * @param account      bank account
     * @param transactions account transactions
     * @return PDF bytes
     * @throws BankException on PDF generation error
     */
    public byte[] renderStatementPdf(Account account, List<Transaction> transactions) throws BankException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(25, 55, 109));
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.DARK_GRAY);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);

            Paragraph title = new Paragraph("Official Bank Account Statement", titleFont);
            title.setAlignment(Element.ALIGN_LEFT);
            title.setSpacingAfter(12);
            document.add(title);

            document.add(new Paragraph("Account Number: " + account.getAccountNumber(), sectionFont));
            document.add(new Paragraph("Account Type: " + account.getType(), bodyFont));
            document.add(new Paragraph("Owner: " + account.getOwner().getName()
                    + " (" + account.getOwner().getPhone() + ")", bodyFont));
            document.add(new Paragraph("Current Balance: $" + formatMoney(account.getBalance()), sectionFont));
            document.add(new Paragraph("Generated At: " + formatDate(LocalDateTime.now()), bodyFont));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(new float[]{1.2f, 2.0f, 2.2f, 2.5f, 3.2f});
            table.setWidthPercentage(100);

            String[] headers = {"ID", "Type", "Amount ($)", "Target Account", "Date"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(new Color(25, 55, 109));
                cell.setPadding(6);
                table.addCell(cell);
            }

            if (transactions.isEmpty()) {
                PdfPCell emptyCell = new PdfPCell(new Phrase("No transactions recorded.", bodyFont));
                emptyCell.setColspan(5);
                emptyCell.setPadding(8);
                table.addCell(emptyCell);
            } else {
                for (Transaction tx : transactions) {
                    table.addCell(new Phrase(String.valueOf(tx.getId()), bodyFont));
                    table.addCell(new Phrase(tx.getType() != null ? tx.getType().name() : "", bodyFont));
                    table.addCell(new Phrase(formatMoney(tx.getAmount()), bodyFont));
                    table.addCell(new Phrase(
                            tx.getTargetAccountNumber() != null ? tx.getTargetAccountNumber() : "-", bodyFont));
                    table.addCell(new Phrase(formatDate(tx.getDate()), bodyFont));
                }
            }

            document.add(table);
            document.close();
            return out.toByteArray();
        } catch (DocumentException | IOException ex) {
            throw new BankException("Failed to generate PDF statement", ex);
        }
    }

    private List<Transaction> fetchTransactions(String accountNumber) throws BankException {
        if (accountNumber == null || accountNumber.isBlank()) {
            return bankService.getAllTransactions();
        }
        return bankService.getHistory(accountNumber.trim());
    }

    private void ensureParentDirectory(Path outputPath) throws BankException {
        try {
            Path parent = outputPath.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException ex) {
            throw new BankException("Could not create export directory for " + outputPath, ex);
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r");
        if (!needsQuotes) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private String formatMoney(BigDecimal amount) {
        if (amount == null) {
            return "0.00";
        }
        return amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP).toPlainString();
    }

    private String formatDate(LocalDateTime dateTime) {
        return dateTime != null ? DATE_FORMATTER.format(dateTime) : "";
    }

    private String safeStr(String value) {
        return value != null ? value : "";
    }
}
