package com.bank.controller;

import com.bank.exception.BankException;
import com.bank.model.Role;
import com.bank.model.User;
import com.bank.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    private AuthController authController;

    @BeforeEach
    void setUp() {
        authController = new AuthController(authService);
    }

    @Test
    void registerRejectsPasswordConfirmationMismatch() {
        AuthController.RegisterRequest request = request("alice", "Secret@123", "Secret@321", null);

        BankException exception = assertThrows(BankException.class, () -> authController.register(request));

        assertEquals("Password and Confirm Password do not match", exception.getMessage());
        verifyNoInteractions(authService);
    }

    @Test
    void registerWithoutConfirmationPreservesLegacyRequestAndResponse() throws Exception {
        when(authService.registerCustomer("alice", "Secret@123", "Alice", "555-0100"))
                .thenReturn(new User(2, "alice", "password-hash", Role.CUSTOMER, 0, false, 7));

        ResponseEntity<Map<String, Object>> response = authController.register(
                request("alice", "Secret@123", null, null));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(Map.of("username", "alice", "role", "CUSTOMER", "customerId", 7,
                "message", "Registration successful"), response.getBody());
        assertFalse(response.getBody().containsKey("confirmPassword"));
        assertFalse(response.getBody().containsValue("password-hash"));
    }

    @Test
    void registerWithClaimDelegatesCodeWithoutReturningIt() throws Exception {
        when(authService.registerCustomerWithClaim(
                "alice", "Secret@123", "Alice", "555-0100", "claim-code"))
                .thenReturn(new User(2, "alice", "password-hash", Role.CUSTOMER, 0, false, 7));

        ResponseEntity<Map<String, Object>> response = authController.register(
                request("alice", "Secret@123", "Secret@123", "claim-code"));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(7, response.getBody().get("customerId"));
        assertFalse(response.getBody().containsKey("claimCode"));
        assertFalse(response.getBody().containsValue("password-hash"));
    }

    private AuthController.RegisterRequest request(String username,
                                                   String password,
                                                   String confirmPassword,
                                                   String claimCode) {
        AuthController.RegisterRequest request = new AuthController.RegisterRequest();
        request.setUsername(username);
        request.setPassword(password);
        request.setConfirmPassword(confirmPassword);
        request.setFullName("Alice");
        request.setPhone("555-0100");
        request.setClaimCode(claimCode);
        return request;
    }
}
