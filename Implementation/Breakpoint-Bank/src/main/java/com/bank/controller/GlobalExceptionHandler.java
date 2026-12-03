package com.bank.controller;

import com.bank.dto.ErrorResponse;
import com.bank.exception.AccountLockedException;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.AuthenticationException;
import com.bank.exception.BankException;
import com.bank.exception.DailyLimitExceededException;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidAmountException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Translates domain, validation, security, and unexpected exceptions into structured JSON {@link ErrorResponse}s.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Maps invalid amount errors to HTTP 400.
     *
     * @param ex      exception
     * @param request HTTP request
     * @return 400 Bad Request response
     */
    @ExceptionHandler(InvalidAmountException.class)
    public ResponseEntity<ErrorResponse> handleInvalidAmount(InvalidAmountException ex,
                                                             HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    /**
     * Maps Jakarta validation errors to HTTP 400.
     *
     * @param ex      validation exception
     * @param request HTTP request
     * @return 400 Bad Request response
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                                                          HttpServletRequest request) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return buildResponse(HttpStatus.BAD_REQUEST, details, request);
    }

    /**
     * Maps malformed request payloads or query parameters to HTTP 400.
     *
     * @param ex      exception
     * @param request HTTP request
     * @return 400 Bad Request response
     */
    @ExceptionHandler({
            IllegalArgumentException.class,
            MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<ErrorResponse> handleBadInput(Exception ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    /**
     * Maps authentication failures to HTTP 401.
     *
     * @param ex      exception
     * @param request HTTP request
     * @return 401 Unauthorized response
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex,
                                                              HttpServletRequest request) {
        return buildResponse(HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
    }

    /**
     * Maps role/ownership access denials to HTTP 403.
     *
     * @param ex      exception
     * @param request HTTP request
     * @return 403 Forbidden response
     */
    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(SecurityException ex,
                                                            HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage(), request);
    }

    /**
     * Maps missing static resources or accounts to HTTP 404.
     *
     * @param ex      exception
     * @param request HTTP request
     * @return 404 Not Found response
     */
    @ExceptionHandler({AccountNotFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFound(Exception ex,
                                                        HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    /**
     * Maps insufficient funds and daily limit breaches to HTTP 422.
     *
     * @param ex      exception
     * @param request HTTP request
     * @return 422 Unprocessable Entity response
     */
    @ExceptionHandler({InsufficientFundsException.class, DailyLimitExceededException.class})
    public ResponseEntity<ErrorResponse> handleBusinessLimit(BankException ex,
                                                             HttpServletRequest request) {
        return buildResponse(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), request);
    }

    /**
     * Maps locked account errors to HTTP 423.
     *
     * @param ex      exception
     * @param request HTTP request
     * @return 423 Locked response
     */
    @ExceptionHandler(AccountLockedException.class)
    public ResponseEntity<ErrorResponse> handleLocked(AccountLockedException ex,
                                                      HttpServletRequest request) {
        return buildResponse(HttpStatus.LOCKED, ex.getMessage(), request);
    }

    /**
     * Maps remaining checked {@link BankException}s to HTTP 400.
     *
     * @param ex      exception
     * @param request HTTP request
     * @return 400 Bad Request response
     */
    @ExceptionHandler(BankException.class)
    public ResponseEntity<ErrorResponse> handleBankException(BankException ex,
                                                             HttpServletRequest request) {
        LOGGER.error("Bank operation error on {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    /**
     * Fallback handler mapping unexpected exceptions to HTTP 500.
     *
     * @param ex      unexpected exception
     * @param request HTTP request
     * @return 500 Internal Server Error response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        LOGGER.error("Unhandled server error on {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request);
    }

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status,
                                                        String message,
                                                        HttpServletRequest request) {
        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}
