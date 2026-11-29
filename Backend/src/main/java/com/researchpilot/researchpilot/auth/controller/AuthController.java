package com.researchpilot.researchpilot.auth.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.researchpilot.researchpilot.auth.dto.AuthResponse;
import com.researchpilot.researchpilot.auth.dto.LoginRequest;
import com.researchpilot.researchpilot.auth.dto.RegisterRequest;
import com.researchpilot.researchpilot.auth.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController 
@RequestMapping("api/auth")
public class AuthController {
    AuthService authService;
    AuthController(AuthService authService) {
        this.authService = authService;
    }
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
        return ResponseEntity.ok(authService.register(registerRequest));
    }
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(
            authService.login(loginRequest)
        );
    } 
}
