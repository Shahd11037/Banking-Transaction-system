package com.bank.controller;

import com.bank.config.TokenAuthFilter;
import com.bank.exception.AccountLockedException;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.AuthenticationException;
import com.bank.exception.DailyLimitExceededException;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidAmountException;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {
        AuthController.class,
        AccountController.class,
        TransactionController.class,
        AdminController.class
})
@Import({TokenAuthFilter.class, GlobalExceptionHandler.class})
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BankService bankService;
    @MockBean
    private AuthService authService;
    @MockBean
    private AuditService auditService;
    @MockBean
    private ExportService exportService;

    private User customerUser;
    private User adminUser;
    private SavingsAccount sampleAccount;

    @BeforeEach
    void setUp() {
        customerUser = new User(2, "alice", "hash", Role.CUSTOMER, 0, false, 10);
        adminUser = new User(1, "admin", "hash", Role.ADMIN, 0, false, null);
        sampleAccount = new SavingsAccount("ACC100", new BigDecimal("500.00"),
                new Customer(10, "Alice", "010123"));

        when(authService.validateSession("cust-token")).thenReturn(Optional.of(customerUser));
        when(authService.validateSession("admin-token")).thenReturn(Optional.of(adminUser));
    }

    @Test
    void loginRegisterAndUnauthorizedRequests() throws Exception {
        when(authService.login("alice", "pass123")).thenReturn(customerUser);
        when(authService.createSession(customerUser)).thenReturn("cust-token");

        when(authService.registerCustomer("newuser", "Pass@123", "New User", "0100000"))
                .thenReturn(new User(3, "newuser", "hash", Role.CUSTOMER, 0, false, 20));
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"newuser\",\"password\":\"Pass@123\",\"fullName\":\"New User\",\"phone\":\"0100000\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("newuser"));

        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer cust-token"))
                .andExpect(status().isOk());
        verify(authService).logout("cust-token");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"pass123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("cust-token"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"));

        when(authService.login("locked", "x")).thenThrow(new AccountLockedException("Locked"));
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"locked\",\"password\":\"x\"}"))
                .andExpect(status().isLocked())
                .andExpect(jsonPath("$.status").value(423));

        when(authService.login("bad", "x")).thenThrow(new AuthenticationException("Invalid"));
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"bad\",\"password\":\"x\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        // Missing token on protected endpoint -> 401
        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void accountCrudDepositWithdrawPdfAndStats() throws Exception {
        when(bankService.getCustomerById(10)).thenReturn(sampleAccount.getOwner());
        when(bankService.createAccount(
                any(), eq(AccountType.SAVINGS), eq(new BigDecimal("500.00")),
                eq("alice"), eq(Role.CUSTOMER), any()))
                .thenReturn(sampleAccount);

        mockMvc.perform(post("/api/accounts")
                        .header("Authorization", "Bearer cust-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"SAVINGS\",\"initialBalance\":500.00,\"ownerUsername\":\"someone_else\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("ACC100"))
                .andExpect(jsonPath("$.customerId").value(10))
                .andExpect(jsonPath("$.balance").value(500.00));
        verify(bankService).createAccount(
                eq(sampleAccount.getOwner()), eq(AccountType.SAVINGS),
                eq(new BigDecimal("500.00")), eq("alice"), eq(Role.CUSTOMER), eq("someone_else"));

        when(bankService.getAccountsByCustomerId(10)).thenReturn(List.of(sampleAccount));
        mockMvc.perform(get("/api/accounts")
                        .header("Authorization", "Bearer cust-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].accountNumber").value("ACC100"));

        when(bankService.getAccount("ACC100")).thenReturn(sampleAccount);
        SavingsAccount afterDeposit = new SavingsAccount("ACC100", new BigDecimal("700.00"), sampleAccount.getOwner());
        when(bankService.deposit("ACC100", new BigDecimal("200.00"), "alice")).thenReturn(afterDeposit);

        mockMvc.perform(post("/api/accounts/ACC100/deposit")
                        .header("Authorization", "Bearer cust-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":200.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(700.00));

        when(bankService.withdraw("ACC100", new BigDecimal("9999.00"), "alice"))
                .thenThrow(new InsufficientFundsException("Insufficient funds"));
        mockMvc.perform(post("/api/accounts/ACC100/withdraw")
                        .header("Authorization", "Bearer cust-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":9999.00}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));

        when(exportService.exportStatementToPdfBytes("ACC100")).thenReturn(new byte[]{1, 2, 3});
        mockMvc.perform(get("/api/accounts/ACC100/statement.pdf")
                        .header("Authorization", "Bearer cust-token"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));

        when(bankService.getHistory("ACC100")).thenReturn(List.of(
                new Transaction(1, TransactionType.DEPOSIT, new BigDecimal("500.00"), LocalDateTime.now(), "ACC100")
        ));
        mockMvc.perform(get("/api/accounts/ACC100/stats")
                        .header("Authorization", "Bearer cust-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeposits").value(500.00))
                .andExpect(jsonPath("$.monthlyTotals.length()").value(6));
    }

    @Test
    void transferHistoryErrorMappingsAndAdminAuthorization() throws Exception {
        when(bankService.getAccount("ACC100")).thenReturn(sampleAccount);
        when(bankService.getAccount("MISSING")).thenThrow(new AccountNotFoundException("Not found"));

        mockMvc.perform(get("/api/accounts/MISSING")
                        .header("Authorization", "Bearer cust-token"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        // Validation failure -> 400
        mockMvc.perform(post("/api/accounts/ACC100/deposit")
                        .header("Authorization", "Bearer cust-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // Daily limit -> 422
        doThrow(new DailyLimitExceededException("Limit exceeded"))
                .when(bankService).transfer("ACC100", "ACC200", new BigDecimal("6000.00"), "alice");
        mockMvc.perform(post("/api/transfer")
                        .header("Authorization", "Bearer cust-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fromAccountNumber\":\"ACC100\",\"toAccountNumber\":\"ACC200\",\"amount\":6000.00}"))
                .andExpect(status().isUnprocessableEntity());

        // Customer blocked from admin endpoint -> 403
        mockMvc.perform(get("/api/admin/audit-log")
                        .header("Authorization", "Bearer cust-token"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        // Admin allowed
        when(auditService.getAllLogs()).thenReturn(List.of(
                new AuditLog(1, "admin", "LOGIN", "ok", null, "NORMAL", LocalDateTime.now())));
        mockMvc.perform(get("/api/admin/audit-log")
                        .header("Authorization", "Bearer admin-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].action").value("LOGIN"));

        when(bankService.applyMonthlyInterestAndFees("admin")).thenReturn(Map.of("ACC100", new BigDecimal("1.25")));
        mockMvc.perform(post("/api/admin/interest")
                        .header("Authorization", "Bearer admin-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.processedAccounts").value(1));

        mockMvc.perform(post("/api/admin/users/alice/unlock")
                        .header("Authorization", "Bearer admin-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User 'alice' unlocked"));

        when(bankService.getHistory(eq("ACC100"), any(), any(), eq(TransactionType.DEPOSIT), any(), any()))
                .thenReturn(List.of(new Transaction(1, TransactionType.DEPOSIT,
                        new BigDecimal("100.00"), LocalDateTime.now(), "ACC100")));
        mockMvc.perform(get("/api/accounts/ACC100/history?from=2026-01-01&to=2026-12-31&type=DEPOSIT&min=10&max=500")
                        .header("Authorization", "Bearer cust-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("DEPOSIT"));

        // InvalidAmountException directly
        when(bankService.deposit("ACC100", new BigDecimal("1.00"), "alice"))
                .thenThrow(new InvalidAmountException("Invalid"));
        mockMvc.perform(post("/api/accounts/ACC100/deposit")
                        .header("Authorization", "Bearer cust-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":1.00}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void adminCreateAccountForOwnerUsernameAndUnknownOwnerReturns404() throws Exception {
        when(bankService.createAccount(
                any(), eq(AccountType.SAVINGS), eq(new BigDecimal("300.00")),
                eq("admin"), eq(Role.ADMIN), eq("alice")))
                .thenReturn(sampleAccount);

        mockMvc.perform(post("/api/accounts")
                        .header("Authorization", "Bearer admin-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"SAVINGS\",\"initialBalance\":300.00,\"ownerUsername\":\"alice\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("ACC100"))
                .andExpect(jsonPath("$.customerId").value(10))
                .andExpect(jsonPath("$.ownerName").value("Alice"));

        when(bankService.createAccount(
                any(), eq(AccountType.CHECKING), eq(new BigDecimal("100.00")),
                eq("admin"), eq(Role.ADMIN), eq("missing_user")))
                .thenThrow(new AccountNotFoundException("User not found: missing_user"));

        mockMvc.perform(post("/api/accounts")
                        .header("Authorization", "Bearer admin-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"CHECKING\",\"initialBalance\":100.00,\"ownerUsername\":\"missing_user\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
