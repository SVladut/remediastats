package com.example.remediaStats.modules.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO pentru login request
 */
public class LoginRequest {
    
    @NotBlank(message = "Username-ul este obligatoriu")
    private String username;
    
    @NotBlank(message = "Parola este obligatorie")
    private String password;

    public LoginRequest() {
    }

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
