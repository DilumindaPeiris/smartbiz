package com.smartbiz.controller;

import com.smartbiz.dto.auth.AuthResponse;
import com.smartbiz.dto.auth.LoginRequest;
import com.smartbiz.dto.auth.RegisterRequest;
import com.smartbiz.security.CustomUserDetails;
import com.smartbiz.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Authentication endpoints for Web & Mobile clients.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /**
     * Protected endpoint — requires a valid "Authorization: Bearer <token>" header.
     * Useful for verifying the JWT and fetching the current logged-in profile.
     */
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(@AuthenticationPrincipal CustomUserDetails user) {
        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("userId", user.getUserId());
        profile.put("fullName", user.getFullName());
        profile.put("email", user.getUsername());
        profile.put("role", user.getRole().name());
        profile.put("businessId", user.getBusinessId());
        profile.put("businessName", user.getBusinessName());
        return ResponseEntity.ok(profile);
    }
}
