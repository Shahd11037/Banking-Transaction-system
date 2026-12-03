package com.bank.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for user authentication.
 */
public class LoginRequest {

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    /** @return login username */
    public String getUsername() {
        return username;
    }

    /** @param username login username */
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
}
