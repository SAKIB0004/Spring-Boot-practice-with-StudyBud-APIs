package com.studybud.service;

import com.studybud.dto.response.TokenResponse;
import com.studybud.entity.BlacklistedToken;
import com.studybud.entity.User;
import com.studybud.repository.BlacklistedTokenRepository;
import com.studybud.repository.UserRepository;
import com.studybud.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;

@Service
public class TokenRefreshService {

    private final JwtService jwtService;
    private final BlacklistedTokenRepository blacklistedTokenRepository;
    private final UserRepository userRepository;

    public TokenRefreshService(
            JwtService jwtService,
            BlacklistedTokenRepository blacklistedTokenRepository,
            UserRepository userRepository
    ) {
        this.jwtService = jwtService;
        this.blacklistedTokenRepository = blacklistedTokenRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TokenResponse refresh(String refreshToken) {

        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BadCredentialsException(
                    "Invalid or expired refresh token."
            );
        }

        if (!jwtService.isTokenValid(refreshToken)
                || !jwtService.isRefreshToken(refreshToken)) {
            throw new BadCredentialsException(
                    "Invalid or expired refresh token."
            );
        }

        String tokenId = jwtService.extractTokenId(refreshToken);

        if (blacklistedTokenRepository.existsByTokenId(tokenId)) {
            throw new BadCredentialsException(
                    "Invalid or expired refresh token."
            );
        }

        String email = jwtService.extractEmail(refreshToken);

        User user = userRepository.findByEmail(email)
                .filter(existingUser ->
                        Boolean.TRUE.equals(existingUser.getActive())
                )
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid or expired refresh token."
                        )
                );

        Date expiration = jwtService.extractExpiration(refreshToken);

        BlacklistedToken blacklistedToken = new BlacklistedToken(
                tokenId,
                expiration.getTime()
        );

        blacklistedTokenRepository.save(blacklistedToken);

        String newAccessToken =
                jwtService.generateAccessToken(user.getEmail());

        String newRefreshToken =
                jwtService.generateRefreshToken(user.getEmail());

        return new TokenResponse(newRefreshToken, newAccessToken);
    }

    @Transactional
    public void logout(String refreshToken) {

        if (refreshToken == null || refreshToken.isBlank()
                || !jwtService.isTokenValid(refreshToken)
                || !jwtService.isRefreshToken(refreshToken)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid or expired refresh token."
            );
        }

        String tokenId = jwtService.extractTokenId(refreshToken);

        if (tokenId == null || tokenId.isBlank()
                || blacklistedTokenRepository.existsByTokenId(tokenId)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid or expired refresh token."
            );
        }

        Long expiresAt = jwtService.extractExpirationTimestamp(refreshToken);

        BlacklistedToken blacklistedToken =
                new BlacklistedToken(tokenId, expiresAt);

        blacklistedTokenRepository.save(blacklistedToken);
    }
}