package com.bank.controller;

import com.bank.dto.LoginRequest;
import com.bank.exception.BankException;
import com.bank.model.User;
import com.bank.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST endpoints for customer registration, bearer-token login, and logout.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String BEARER_PREFIX = "Bearer ";

    private final AuthService authService;

    /**
     * Constructs an AuthController.
     *
     * @param authService authentication service
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Registers a new CUSTOMER user and associated customer profile.
     *
     * @param request registration payload
     * @return created user summary
     * @throws BankException on duplicate username or validation error
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request)
            throws BankException {
        if (request.getConfirmPassword() != null
                && !request.getPassword().equals(request.getConfirmPassword())) {
            throw new BankException("Password and Confirm Password do not match");
        }

        User user = request.getClaimCode() == null || request.getClaimCode().isBlank()
                ? authService.registerCustomer(
                        request.getUsername(), request.getPassword(), request.getFullName(), request.getPhone())
                : authService.registerCustomerWithClaim(
                        request.getUsername(), request.getPassword(), request.getFullName(), request.getPhone(),
                        request.getClaimCode());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("username", user.getUsername());
        body.put("role", user.getRole().name());
        body.put("customerId", user.getCustomerId());
        body.put("message", "Registration successful");
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    /**
     * Authenticates user credentials and issues an in-memory UUID bearer token.
     *
     * @param request login payload
     * @return token and user metadata
     * @throws BankException on invalid credentials or locked account
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequest request)
            throws BankException {
        User user = authService.login(request.getUsername(), request.getPassword());
        String token = authService.createSession(user);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("token", token);
        body.put("username", user.getUsername());
        body.put("role", user.getRole().name());
        body.put("customerId", user.getCustomerId());
        return ResponseEntity.ok(body);
    }

    /**
     * Invalidates the caller's bearer session token.
     *
     * @param request HTTP request containing Authorization header
     * @return confirmation message
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            authService.logout(header.substring(BEARER_PREFIX.length()).trim());
        }
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    /**
     * Validated payload for customer self-registration.
     */
    public static class RegisterRequest {

        @NotBlank(message = "Username is required")
        private String username;

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;

        private String confirmPassword;

        @NotBlank(message = "Full name is required")
        private String fullName;

        @NotBlank(message = "Phone is required")
        private String phone;

        private String claimCode;

        /** @return username */
        public String getUsername() {
            return username;
        }

        /** @param username username */
        public void setUsername(String username) {
            this.username = username;
        }

        /** @return plain-text password */
        public String getPassword() {
            return password;
        }

        /** @param password plain-text password */
        public void setPassword(String password) {
            this.password = password;
        }

        /** @return password confirmation used only for validation */
        public String getConfirmPassword() {
            return confirmPassword;
        }

        /** @param confirmPassword password confirmation */
        public void setConfirmPassword(String confirmPassword) {
            this.confirmPassword = confirmPassword;
        }

        /** @return customer full name */
        public String getFullName() {
            return fullName;
        }

        /** @param fullName customer full name */
        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        /** @return customer phone */
        public String getPhone() {
            return phone;
        }

        /** @param phone customer phone */
        public void setPhone(String phone) {
            this.phone = phone;
        }

        /** @return optional bank account claim code */
        public String getClaimCode() {
            return claimCode;
        }

        /** @param claimCode optional bank account claim code */
        public void setClaimCode(String claimCode) {
            this.claimCode = claimCode;
        }
    }
}
