package com.example.remediaStats.controller;

import com.example.remediaStats.DTO.login.LoginRequestDto;
import com.example.remediaStats.DTO.login.LoginResponseDto;
import com.example.remediaStats.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@Slf4j
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDto request, HttpServletRequest httpRequest) {


        try {
            if (request == null) {
                System.out.println("Login request body este null.");
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("Request body lipsă.");
            }


            LoginResponseDto response = authService.login(request);


            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(e.getMessage());

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("A apărut o eroare internă la autentificare.");
        }
    }
}