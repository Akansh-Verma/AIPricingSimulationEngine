package com.pricing.ingestion.controller;

import com.pricing.auth.dto.AuthResponse;
import com.pricing.auth.dto.LoginRequest;
import com.pricing.auth.dto.RefreshTokenRequest;
import com.pricing.auth.entity.User;
import com.pricing.auth.entity.UserRole;
import com.pricing.auth.provider.JwtTokenProvider;
import com.pricing.auth.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication and JWT token APIs")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    @Operation(summary = "Login with username and password")
    @ApiResponse(responseCode = "200", description = "Login successful, returns JWT tokens")
    @ApiResponse(responseCode = "401", description = "Invalid credentials")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            User user = userRepository.findByUsername(loginRequest.getUsername())
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));

            String accessToken = jwtTokenProvider.generateAccessToken(
                    user.getUsername(),
                    user.getId().toString(),
                    user.getRole().name()
            );
            String refreshToken = jwtTokenProvider.generateRefreshToken(user.getUsername());

            log.info("User {} logged in successfully", user.getUsername());

            return ResponseEntity.ok(AuthResponse.of(accessToken, refreshToken, jwtTokenProvider.getExpirationTime()));
        } catch (AuthenticationException e) {
            log.warn("Login failed for user {}: {}", loginRequest.getUsername(), e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token using refresh token")
    @ApiResponse(responseCode = "200", description = "New access token generated")
    @ApiResponse(responseCode = "401", description = "Invalid or expired refresh token")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest refreshRequest) {
        if (!jwtTokenProvider.validateToken(refreshRequest.getRefreshToken())) {
            log.warn("Invalid refresh token attempt");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String username = jwtTokenProvider.extractUsername(refreshRequest.getRefreshToken());
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String newAccessToken = jwtTokenProvider.generateAccessToken(
                user.getUsername(),
                user.getId().toString(),
                user.getRole().name()
        );
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user.getUsername());

        log.info("Refresh token renewed for user {}", username);

        return ResponseEntity.ok(AuthResponse.of(newAccessToken, newRefreshToken, jwtTokenProvider.getExpirationTime()));
    }
}
