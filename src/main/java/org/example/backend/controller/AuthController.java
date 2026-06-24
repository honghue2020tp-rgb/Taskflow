package org.example.backend.controller;

import jakarta.validation.Valid;
import org.example.backend.dto.request.LoginRequest;
import org.example.backend.dto.request.TokenRefreshRequest;
import org.example.backend.dto.response.AuthResponse;
import org.example.backend.dto.response.TokenRefreshResponse;
import org.example.backend.service.AuthService;
import org.example.backend.service.RefreshTokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.example.backend.dto.request.RegisterRequest;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest registerRequest){
       return ResponseEntity.ok(
               authService.register(registerRequest)
       );
    }
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(
                authService.login(loginRequest)
        );
    }
    @PostMapping("/refresh")
    public ResponseEntity<TokenRefreshResponse> refresh(@Valid @RequestBody TokenRefreshRequest tokenRefreshRequest){
        return ResponseEntity.ok(
                authService.refreshToken(tokenRefreshRequest)
        );
    }
    @DeleteMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@AuthenticationPrincipal UserDetails userDetails){
        authService.logout(userDetails.getUsername());
        Map<String, String> response = new HashMap<>();
        response.put("message", "Logged out sucessfully");
        return ResponseEntity.ok(response);
    }
}
