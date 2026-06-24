package org.example.backend.service;

import org.example.backend.dto.request.TokenRefreshRequest;
import org.example.backend.dto.response.AuthResponse;
import org.example.backend.dto.response.TokenRefreshResponse;
import org.springframework.stereotype.Service;
import org.example.backend.dto.request.RegisterRequest;
import org.example.backend.dto.request.LoginRequest;

@Service
public interface AuthService {
    AuthResponse register(RegisterRequest registerRequest);
    AuthResponse login(LoginRequest loginRequest);
    TokenRefreshResponse refreshToken(TokenRefreshRequest tokenRefreshRequest);
    void logout(String email);
}
