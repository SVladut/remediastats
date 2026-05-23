package com.example.remediaStats.modules.auth.service;

import com.example.remediaStats.common.exception.ValidationException;
import com.example.remediaStats.model.User;
import com.example.remediaStats.modules.auth.dto.request.LoginRequest;
import com.example.remediaStats.modules.auth.dto.response.LoginResponse;
import com.example.remediaStats.modules.auth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

/**
 * Serviciu pentru autentificare
 */
@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Autentificare utilizator
     */
    public LoginResponse login(LoginRequest request) {
        // Validează input
        if (request == null || request.getUsername() == null || request.getPassword() == null) {
            throw new ValidationException("Username și parola sunt obligatorii");
        }

        String username = request.getUsername().trim();
        String rawPassword = request.getPassword();

        // Caută utilizatorul după username
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ValidationException(
                        "Username sau parolă invalidă"
                ));

        // Validează parola
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new ValidationException(
                    "Username sau parolă invalidă"
            );
        }

        // Construiește și returnează response-ul
        LoginResponse response = new LoginResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setRole(user.getRole());
        response.setToken(generateSimpleToken(user.getId(), user.getUsername()));
        response.setMessage("Autentificare reușită.");
        response.setSuccess(true);

        return response;
    }

    /**
     * Generează un token simplu (în producție, trebuie JWT)
     */
    private String generateSimpleToken(Long userId, String username) {
        // Placeholder - în producție va fi JWT
        return "token_" + userId + "_" + System.currentTimeMillis();
    }
}
