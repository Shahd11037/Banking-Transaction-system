package com.bank.controller;

import com.bank.config.TokenAuthFilter;
import com.bank.dto.AccountResponse;
import com.bank.dto.AmountRequest;
import com.bank.dto.CreateAccountRequest;
import com.bank.exception.BankException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.Role;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import com.bank.model.User;
import com.bank.service.AuthService;
import com.bank.service.BankService;
import com.bank.service.ExportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for account creation, lookup, deposits, withdrawals, PDF statements, and statistics.
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private static final int STATS_MONTHS = 6;
    private static final int MONEY_SCALE = 2;

    private final BankService bankService;
    private final AuthService authService;
    private final ExportService exportService;

    /**
     * Constructs an AccountController.
     *
     * @param bankService   core banking service
     * @param authService   authentication/ownership service
     * @param exportService export service
     */
    public AccountController(BankService bankService,
                             AuthService authService,
                             ExportService exportService) {
        this.bankService = bankService;
        this.authService = authService;
        this.exportService = exportService;
    }

    /**
     * Opens a new bank account for the authenticated customer or for a specified customer (ADMIN).
     *
     * @param request account creation payload
     * @param httpReq HTTP request with authenticated user
     * @return created {@link AccountResponse}
     * @throws BankException on validation or database error
     */
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request,
                                                         HttpServletRequest httpReq) throws BankException {
        User user = getAuthenticatedUser(httpReq);
        Customer fallbackOwner = (user.getRole() == Role.CUSTOMER && user.getCustomerId() != null)
                ? bankService.getCustomerById(user.getCustomerId())
                : new Customer(request.getCustomerName(), request.getCustomerPhone());
        Account created = bankService.createAccount(
                fallbackOwner,
                request.getType(),
                request.getInitialBalance(),
                user.getUsername(),
                user.getRole(),
                request.getOwnerUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(AccountResponse.from(created));
    }

    /**
     * Lists accounts visible to the authenticated user (all for ADMIN, owned for CUSTOMER).
     *
     * @param httpReq HTTP request
     * @return list of {@link AccountResponse}
     * @throws BankException on DB error
     */
    @GetMapping
    public ResponseEntity<List<AccountResponse>> listAccounts(HttpServletRequest httpReq) throws BankException {
        User user = getAuthenticatedUser(httpReq);
        List<Account> accounts = user.getRole() == Role.ADMIN
                ? bankService.getAllAccounts()
                : bankService.getAccountsByCustomerId(user.getCustomerId());
        return ResponseEntity.ok(accounts.stream().map(AccountResponse::from).toList());
    }

    /**
     * Retrieves details for a single account after verifying ownership.
     *
     * @param number  account number
     * @param httpReq HTTP request
     * @return {@link AccountResponse}
     * @throws BankException if account not found
     */
    @GetMapping("/{number}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable String number,
                                                      HttpServletRequest httpReq) throws BankException {
        User user = getAuthenticatedUser(httpReq);
        Account account = bankService.getAccount(number);
        authService.verifyAccountOwnership(user, account);
        return ResponseEntity.ok(AccountResponse.from(account));
    }

    /**
     * Deposits funds into the specified account.
     *
     * @param number  account number
     * @param request deposit amount
     * @param httpReq HTTP request
     * @return updated {@link AccountResponse}
     * @throws BankException on invalid amount or missing account
     */
    @PostMapping("/{number}/deposit")
    public ResponseEntity<AccountResponse> deposit(@PathVariable String number,
                                                   @Valid @RequestBody AmountRequest request,
                                                   HttpServletRequest httpReq) throws BankException {
        User user = getAuthenticatedUser(httpReq);
        Account existing = bankService.getAccount(number);
        authService.verifyAccountOwnership(user, existing);
        Account updated = bankService.deposit(number, request.getAmount(), user.getUsername());
        return ResponseEntity.ok(AccountResponse.from(updated));
    }

    /**
     * Withdraws funds from the specified account.
     *
     * @param number  account number
     * @param request withdrawal amount
     * @param httpReq HTTP request
     * @return updated {@link AccountResponse}
     * @throws BankException on invalid amount, insufficient funds, or daily limit exceeded
     */
    @PostMapping("/{number}/withdraw")
    public ResponseEntity<AccountResponse> withdraw(@PathVariable String number,
                                                    @Valid @RequestBody AmountRequest request,
                                                    HttpServletRequest httpReq) throws BankException {
        User user = getAuthenticatedUser(httpReq);
        Account existing = bankService.getAccount(number);
        authService.verifyAccountOwnership(user, existing);
        Account updated = bankService.withdraw(number, request.getAmount(), user.getUsername());
        return ResponseEntity.ok(AccountResponse.from(updated));
    }

    /**
     * Downloads a PDF account statement generated via OpenPDF.
     *
     * @param number  account number
     * @param httpReq HTTP request
     * @return PDF binary response
     * @throws BankException on lookup or PDF error
     */
    @GetMapping("/{number}/statement.pdf")
    public ResponseEntity<byte[]> downloadStatementPdf(@PathVariable String number,
                                                       HttpServletRequest httpReq) throws BankException {
        User user = getAuthenticatedUser(httpReq);
        Account existing = bankService.getAccount(number);
        authService.verifyAccountOwnership(user, existing);
        byte[] pdf = exportService.exportStatementToPdfBytes(number);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"statement_" + number + ".pdf\"")
                .body(pdf);
    }

    /**
     * Computes summary statistics and last-6-months chart totals for an account.
     *
     * @param number  account number
     * @param httpReq HTTP request
     * @return statistics JSON map
     * @throws BankException if account missing
     */
    @GetMapping("/{number}/stats")
    public ResponseEntity<Map<String, Object>> getAccountStats(@PathVariable String number,
                                                               HttpServletRequest httpReq) throws BankException {
        User user = getAuthenticatedUser(httpReq);
        Account account = bankService.getAccount(number);
        authService.verifyAccountOwnership(user, account);
        List<Transaction> txs = bankService.getHistory(number);

        BigDecimal totalDeposits = txs.stream()
                .filter(tx -> tx.getType() == TransactionType.DEPOSIT)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        BigDecimal totalWithdrawals = txs.stream()
                .filter(tx -> tx.getType() == TransactionType.WITHDRAW || tx.getType() == TransactionType.TRANSFER)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        YearMonth currentMonth = YearMonth.now();
        List<Map<String, Object>> monthlyTotals = new ArrayList<>();
        for (int i = STATS_MONTHS - 1; i >= 0; i--) {
            YearMonth ym = currentMonth.minusMonths(i);
            BigDecimal monthIn = txs.stream()
                    .filter(tx -> tx.getDate() != null && YearMonth.from(tx.getDate()).equals(ym))
                    .filter(tx -> tx.getType() == TransactionType.DEPOSIT)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .setScale(MONEY_SCALE, RoundingMode.HALF_UP);
            BigDecimal monthOut = txs.stream()
                    .filter(tx -> tx.getDate() != null && YearMonth.from(tx.getDate()).equals(ym))
                    .filter(tx -> tx.getType() == TransactionType.WITHDRAW || tx.getType() == TransactionType.TRANSFER)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

            Map<String, Object> monthEntry = new LinkedHashMap<>();
            monthEntry.put("month", ym.toString());
            monthEntry.put("deposits", monthIn);
            monthEntry.put("withdrawals", monthOut);
            monthlyTotals.add(monthEntry);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("accountNumber", number);
        result.put("totalDeposits", totalDeposits);
        result.put("totalWithdrawals", totalWithdrawals);
        result.put("transactionCount", txs.size());
        result.put("monthlyTotals", monthlyTotals);
        return ResponseEntity.ok(result);
    }

    private User getAuthenticatedUser(HttpServletRequest request) {
        User user = (User) request.getAttribute(TokenAuthFilter.AUTH_USER_ATTR);
        if (user == null) {
            throw new SecurityException("Authenticated user not present in request context");
        }
        return user;
    }
}
