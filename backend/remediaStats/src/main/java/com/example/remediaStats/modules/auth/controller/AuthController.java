package com.example.remediaStats.modules.auth.controller;

import com.example.remediaStats.common.constants.AppConstants;
import com.example.remediaStats.modules.auth.dto.request.LoginRequest;
import com.example.remediaStats.modules.auth.dto.response.LoginResponse;
import com.example.remediaStats.modules.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller pentru autentificare
 */
@RestController
@RequestMapping(AppConstants.API_AUTH)
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * POST /api/auth/login - autentifică utilizatorul
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
