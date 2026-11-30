
package com.studybud.controller;

import com.studybud.dto.request.LoginRequest;
import com.studybud.dto.request.RefreshTokenRequest;
import com.studybud.dto.request.RegisterRequest;
import com.studybud.dto.response.RegisterResponse;
import com.studybud.dto.response.TokenResponse;
import com.studybud.entity.User;
import com.studybud.security.JwtService;
import com.studybud.service.AuthenticationService;
import com.studybud.service.RegistrationService;
import com.studybud.service.TokenRefreshService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final JwtService jwtService;
    private final TokenRefreshService tokenRefreshService;
    private final RegistrationService registrationService;

    public AuthenticationController(
            AuthenticationService authenticationService,
            JwtService jwtService,
            TokenRefreshService tokenRefreshService,
            RegistrationService registrationService
    ) {
        this.authenticationService = authenticationService;
        this.jwtService = jwtService;
        this.tokenRefreshService = tokenRefreshService;
        this.registrationService = registrationService;
    }

    @PostMapping("/register/")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        RegisterResponse response = registrationService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/token/")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        try {
            User user = authenticationService.authenticate(request.email(), request.password());

            String accessToken = jwtService.generateAccessToken(user.getEmail());

            String refreshToken = jwtService.generateRefreshToken(user.getEmail());

            return ResponseEntity.ok(new TokenResponse(refreshToken, accessToken));

        } catch (BadCredentialsException exception) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("detail", "Invalid email or password"));
        }
    }

    @PostMapping("/token/refresh/")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest request) {
        try {
            TokenResponse response = tokenRefreshService.refresh(request.refresh());

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException exception) {
            return ResponseEntity.badRequest().body(Map.of("detail", "Invalid or expired refresh token."));
        }
    }

    @PostMapping("/logout/")
    public ResponseEntity<Map<String, String>> logout(
            @RequestBody RefreshTokenRequest request,
            Authentication authentication) {

        // Check authentication
        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("detail", "Authentication required."));
        }

        try {
            tokenRefreshService.logout(request.refresh());

            return ResponseEntity.ok(
                    Map.of("detail", "Successfully logged out.")
            );

        } catch (ResponseStatusException exception) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "detail",
                            "Invalid or expired refresh token."
                    ));
        }
    }

}
