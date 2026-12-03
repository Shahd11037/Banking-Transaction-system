package com.bank.controller;

import com.bank.config.TokenAuthFilter;
import com.bank.model.Role;
import com.bank.model.User;
import com.bank.service.AuditService;
import com.bank.service.AuthService;
import com.bank.service.BankService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock
    private AuditService auditService;
    @Mock
    private AuthService authService;
    @Mock
    private BankService bankService;
    @Mock
    private HttpServletRequest httpRequest;

    private AdminController adminController;

    @BeforeEach
    void setUp() {
        adminController = new AdminController(auditService, authService, bankService);
    }

    @Test
    void adminCanIssueClaimCodeAndReceivesExpiry() throws Exception {
        User admin = new User(1, "admin", "hash", Role.ADMIN, 0, false, null);
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(7);
        when(httpRequest.getAttribute(TokenAuthFilter.AUTH_USER_ATTR)).thenReturn(admin);
        when(authService.issueClaimCode("ACC-1"))
                .thenReturn(new AuthService.IssuedClaimCode("one-time-code", expiresAt));
        AdminController.ClaimCodeRequest request = new AdminController.ClaimCodeRequest();
        request.setAccountNumber("ACC-1");

        ResponseEntity<Map<String, Object>> response = adminController.issueClaimCode(request, httpRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("one-time-code", response.getBody().get("claimCode"));
        assertEquals(expiresAt, response.getBody().get("expiresAt"));
    }

    @Test
    void customerCannotIssueClaimCode() {
        User customer = new User(2, "alice", "hash", Role.CUSTOMER, 0, false, 7);
        when(httpRequest.getAttribute(TokenAuthFilter.AUTH_USER_ATTR)).thenReturn(customer);
        AdminController.ClaimCodeRequest request = new AdminController.ClaimCodeRequest();
        request.setAccountNumber("ACC-1");

        assertThrows(SecurityException.class, () -> adminController.issueClaimCode(request, httpRequest));
        verifyNoInteractions(authService);
    }
}
