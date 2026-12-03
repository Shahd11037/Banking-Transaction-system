package com.bank.dto;

import java.time.LocalDateTime;

/**
 * Standard JSON error payload returned by {@link com.bank.controller.GlobalExceptionHandler}.
 */
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    /**
     * Default constructor.
     */
    public ErrorResponse() {
    }

    /**
     * Constructs an ErrorResponse with all fields.
     *
     * @param timestamp error occurrence timestamp
     * @param status    HTTP status code
     * @param error     HTTP status reason phrase
     * @param message   human-readable error details
     * @param path      request URI path
     */
    public ErrorResponse(LocalDateTime timestamp, int status, String error, String message, String path) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    /** @return error timestamp */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /** @param timestamp error timestamp */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /** @return HTTP status code */
    public int getStatus() {
        return status;
    }

    /** @param status HTTP status code */
    public void setStatus(int status) {
        this.status = status;
    }

    /** @return HTTP error label */
    public String getError() {
        return error;
    }

    /** @param error HTTP error label */
    public void setError(String error) {
        this.error = error;
    }

    /** @return error message */
    public String getMessage() {
        return message;
    }

    /** @param message error message */
    public void setMessage(String message) {
        this.message = message;
    }

    /** @return request path */
    public String getPath() {
        return path;
    }

    /** @param path request path */
    public void setPath(String path) {
        this.path = path;
    }
}
