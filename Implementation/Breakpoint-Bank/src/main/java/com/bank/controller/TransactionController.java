package com.bank.controller;

import com.bank.config.TokenAuthFilter;
import com.bank.dto.AccountResponse;
import com.bank.dto.TransferRequest;
import com.bank.exception.BankException;
import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import com.bank.model.User;
import com.bank.service.AuthService;
import com.bank.service.BankService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * REST controller for fund transfers and filtered transaction history queries.
 */
@RestController
@RequestMapping("/api")
public class TransactionController {

    private final BankService bankService;
    private final AuthService authService;

    /**
     * Constructs a TransactionController.
     *
     * @param bankService core banking service
     * @param authService authentication/ownership service
     */
    public TransactionController(BankService bankService, AuthService authService) {
        this.bankService = bankService;
        this.authService = authService;
    }

    /**
     * Executes an atomic fund transfer between two accounts.
     *
     * @param request transfer payload
     * @param httpReq HTTP request
     * @return updated source {@link AccountResponse}
     * @throws BankException on validation, balance, daily limit, or DB error
     */
    @PostMapping("/transfer")
    public ResponseEntity<AccountResponse> transfer(@Valid @RequestBody TransferRequest request,
                                                    HttpServletRequest httpReq) throws BankException {
        User user = getAuthenticatedUser(httpReq);
        Account source = bankService.getAccount(request.getFromAccountNumber());
        authService.verifyAccountOwnership(user, source);
        bankService.transfer(
                request.getFromAccountNumber(),
                request.getToAccountNumber(),
                request.getAmount(),
                user.getUsername());
        Account updated = bankService.getAccount(request.getFromAccountNumber());
        return ResponseEntity.ok(AccountResponse.from(updated));
    }

    /**
     * Retrieves filtered transaction history for an account.
     *
     * @param number  account number
     * @param from    optional start date (yyyy-MM-dd or ISO LocalDateTime)
     * @param to      optional end date (yyyy-MM-dd or ISO LocalDateTime)
     * @param type    optional transaction type
     * @param min     optional minimum amount
     * @param max     optional maximum amount
     * @param httpReq HTTP request
     * @return matching transactions
     * @throws BankException if account not found
     */
    @GetMapping("/accounts/{number}/history")
    public ResponseEntity<List<Transaction>> getHistory(
            @PathVariable String number,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) BigDecimal min,
            @RequestParam(required = false) BigDecimal max,
            HttpServletRequest httpReq) throws BankException {
        User user = getAuthenticatedUser(httpReq);
        Account account = bankService.getAccount(number);
        authService.verifyAccountOwnership(user, account);

        LocalDateTime fromDt = parseDateTime(from, true);
        LocalDateTime toDt = parseDateTime(to, false);
        return ResponseEntity.ok(bankService.getHistory(number, fromDt, toDt, type, min, max));
    }

    private LocalDateTime parseDateTime(String raw, boolean startOfDay) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String trimmed = raw.trim();
        try {
            if (trimmed.length() == 10) {
                LocalDate date = LocalDate.parse(trimmed);
                return startOfDay ? date.atStartOfDay() : date.atTime(23, 59, 59);
            }
            return LocalDateTime.parse(trimmed);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid date format '" + raw + "'. Expected yyyy-MM-dd or ISO datetime");
        }
    }

    private User getAuthenticatedUser(HttpServletRequest request) {
        User user = (User) request.getAttribute(TokenAuthFilter.AUTH_USER_ATTR);
        if (user == null) {
            throw new SecurityException("Authenticated user not present in request context");
        }
        return user;
    }
}
