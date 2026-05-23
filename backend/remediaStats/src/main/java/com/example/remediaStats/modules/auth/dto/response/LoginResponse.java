package com.example.remediaStats.modules.auth.dto.response;

/**
 * DTO pentru login response
 */
public class LoginResponse {
    
    private Long id;
    private String username;
    private String role;
    private String email;
    private String token;
    private String message;
    private boolean success;

    public LoginResponse() {
    }

    public LoginResponse(Long id, String username, String role, String email, String token, String message) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.email = email;
        this.token = token;
        this.message = message;
        this.success = true;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}
