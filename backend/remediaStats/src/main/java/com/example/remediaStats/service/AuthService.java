package com.example.remediaStats.service;

import com.example.remediaStats.DTO.login.LoginRequestDto;
import com.example.remediaStats.DTO.login.LoginResponseDto;
import com.example.remediaStats.model.User;
import com.example.remediaStats.repo.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponseDto login(LoginRequestDto request) {

        if (request == null) {
            throw new RuntimeException("Cererea de login este invalidă.");
        }


        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new RuntimeException("Username-ul este obligatoriu.");
        }

        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new RuntimeException("Parola este obligatorie.");
        }

        String username = request.getUsername().trim();
        String rawPassword = request.getPassword();


        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    return new RuntimeException("Utilizator sau parolă invalidă.");
                });


        boolean matches = false;

        try {
            matches = passwordEncoder.matches(rawPassword, user.getPassword());
        } catch (Exception e) {
            throw new RuntimeException("Parola salvată în baza de date nu este într-un format valid.");
        }

        if (!matches) {
            throw new RuntimeException("Utilizator sau parolă invalidă.");
        }


        return new LoginResponseDto(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                "Autentificare reușită."
        );
    }
}