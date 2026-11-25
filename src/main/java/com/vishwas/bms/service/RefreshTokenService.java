package com.vishwas.bms.service;

import com.vishwas.bms.entity.RefreshToken;
import com.vishwas.bms.repository.RefreshTokenRepository;
import com.vishwas.bms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

//    @Value("${jwt.refreshExpirationMs}")
//    private Long refreshTokenDurationMs;

    private final long refreshTokenDurationMs = 7L * 24 * 60 * 60 * 1000;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public String createRefreshToken(UUID userId) {

        var user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        var refreshToken = new RefreshToken();

        refreshToken.setUser(user);
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setExpiresAt(
                Instant.now().plusMillis(refreshTokenDurationMs)
        );

        refreshTokenRepository.save(refreshToken);

        // Raw token is returned once to the controller.
        // It should be placed in an HttpOnly cookie.
        return rawToken;
    }

    public String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new RuntimeException("Failed to hash refresh token", e);
        }
    }

    public boolean isTokenExpired(RefreshToken token) {
        return token.getExpiresAt().isBefore(Instant.now());
    }


    public RefreshToken validateRefreshToken(String rawToken) {

        String hash = hashToken(rawToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHash(hash)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (refreshToken.getRevokedAt() != null) {
            throw new RuntimeException("Refresh token has been revoked");
        }

        if (isTokenExpired(refreshToken)) {
            throw new RuntimeException("Refresh token has expired");
        }

        return refreshToken;
    }


    public void revokeToken(RefreshToken token) {
        token.setRevokedAt(Instant.now());
        refreshTokenRepository.save(token);
    }


}

