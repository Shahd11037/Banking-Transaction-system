package com.bank.config;

import com.bank.dto.ErrorResponse;
import com.bank.model.Role;
import com.bank.model.User;
import com.bank.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Servlet filter validating {@code Authorization: Bearer <token>} headers on protected API endpoints
 * and enforcing ADMIN role access for {@code /api/admin/**}.
 */
@Component
public class TokenAuthFilter extends OncePerRequestFilter {

    /** Request attribute key storing the authenticated {@link User}. */
    public static final String AUTH_USER_ATTR = "authenticatedUser";
    private static final String BEARER_PREFIX = "Bearer ";

    private final AuthService authService;
    private final ObjectMapper objectMapper;

    /**
     * Constructs a TokenAuthFilter.
     *
     * @param authService  authentication/session service
     * @param objectMapper Jackson mapper for JSON error serialization
     */
    public TokenAuthFilter(AuthService authService, ObjectMapper objectMapper) {
        this.authService = authService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (!path.startsWith("/api/")) {
            return true;
        }
        return "/api/auth/login".equals(path) || "/api/auth/register".equals(path);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            writeError(response, request.getRequestURI(), HttpStatus.UNAUTHORIZED,
                    "Missing or invalid Authorization Bearer token");
            return;
        }

        String token = header.substring(BEARER_PREFIX.length()).trim();
        Optional<User> userOpt = authService.validateSession(token);
        if (userOpt.isEmpty()) {
            writeError(response, request.getRequestURI(), HttpStatus.UNAUTHORIZED,
                    "Session token is invalid or expired");
            return;
        }

        User user = userOpt.get();
        if (request.getRequestURI().startsWith("/api/admin/") && user.getRole() != Role.ADMIN) {
            writeError(response, request.getRequestURI(), HttpStatus.FORBIDDEN,
                    "Administrator role required");
            return;
        }

        request.setAttribute(AUTH_USER_ATTR, user);
        filterChain.doFilter(request, response);
    }

    private void writeError(HttpServletResponse response,
                            String path,
                            HttpStatus status,
                            String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                path);
        objectMapper.writeValue(response.getWriter(), body);
    }
}
