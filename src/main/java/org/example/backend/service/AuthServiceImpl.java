package org.example.backend.service;
import jakarta.transaction.Transactional;
import org.example.backend.dto.request.LoginRequest;
import org.example.backend.dto.request.TokenRefreshRequest;
import org.example.backend.dto.response.TokenRefreshResponse;
import org.example.backend.entity.RefreshToken;
import org.example.backend.exception.TokenRefreshException;
import org.example.backend.security.JwtUtil;
import org.example.backend.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.example.backend.repository.UserRepository;
import org.example.backend.dto.response.AuthResponse;
import org.example.backend.dto.request.RegisterRequest;
import org.example.backend.entity.User;
import org.example.backend.service.RefreshTokenService;


@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationManager authenticationManager;

    public AuthServiceImpl( UserRepository userRepository,
                            PasswordEncoder passwordEncoder,
                            JwtUtil jwtUtil,
                            RefreshTokenService refreshTokenService,
                            AuthenticationManager authenticationManager){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.refreshTokenService= refreshTokenService;
        this.authenticationManager = authenticationManager;
    }
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest registerRequest){
        if(userRepository.existsByEmail(registerRequest.getEmail())){
            throw new IllegalArgumentException("Email already exists!");
        }
        User user = new User();
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));

        User savedUser = userRepository.save(user);

        String jwtToken = jwtUtil.generateToken(savedUser.getEmail());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(savedUser.getId());
        return new AuthResponse(jwtToken, refreshToken.getToken(), savedUser.getEmail(), savedUser.getFullName());
    }
    @Override
    @Transactional
    public AuthResponse login(LoginRequest loginRequest){
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                loginRequest.getEmail(),
                loginRequest.getPassword()
                )
                );
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        String jwtToken = jwtUtil.generateToken(user.getEmail());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        return new AuthResponse(jwtToken, refreshToken.getToken(), user.getEmail(), user.getFullName());
    }
    @Override
    @Transactional
    public TokenRefreshResponse refreshToken(TokenRefreshRequest tokenRefreshRequest){
        return refreshTokenService.findByToken(tokenRefreshRequest.getRefreshToken())
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    String token = jwtUtil.generateToken(user.getEmail());
                    RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user.getId());
                    return new TokenRefreshResponse(token, newRefreshToken.getToken());
                })
                .orElseThrow(() -> new TokenRefreshException(tokenRefreshRequest.getRefreshToken(),
                        "Refresh token is not in database!"));
    }

    @Override
    @Transactional
    public void logout(String email){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        refreshTokenService.deleteByUserId(user.getId());
    }
}
