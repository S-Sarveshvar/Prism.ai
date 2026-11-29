package com.researchpilot.researchpilot.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.researchpilot.researchpilot.auth.dto.AuthResponse;
import com.researchpilot.researchpilot.auth.dto.LoginRequest;
import com.researchpilot.researchpilot.auth.dto.RegisterRequest;
import com.researchpilot.researchpilot.auth.entity.User;
import com.researchpilot.researchpilot.auth.respository.UserRepository;
import com.researchpilot.researchpilot.security.JwtService;

@Service 
public class AuthService {
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;
    JwtService jwtService;
    AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }
    public AuthResponse register(RegisterRequest registerRequest) {
        if(userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("Email already exists");
        } 
        User user = new User();
        user.setName(registerRequest.getName());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        userRepository.save(user);
        return new AuthResponse("Registration successful", null);
    }
    public AuthResponse login(LoginRequest request) {
        User user = userRepository
        .findByEmail(request.getEmail())
        .orElseThrow(() ->
                new RuntimeException("User not found"));
        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid Credentials");
        }
        String token = jwtService.generateToken(user.getEmail());
        return new AuthResponse("Login Successful", token);
    }
}
