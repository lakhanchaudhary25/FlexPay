package com.FlexPay.FlexPay.security;
import com.FlexPay.FlexPay.entities.RefreshToken;
import com.FlexPay.FlexPay.entities.User;
import com.FlexPay.FlexPay.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class RefreshTokenService {

    private final RefreshTokenRepository tokenRepository;
    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;
    private final SecureRandom secureRandom = new SecureRandom();

    public String generateRefreshToken(){
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    public String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashedBytes = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashedBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }
    public String createRefreshToken(User user , UUID familyId){
        String rawToken = generateRefreshToken();

        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setUser(user);
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setFamilyId(familyId);

        Instant now = Instant.now();

        refreshToken.setCreatedAt(now);
        refreshToken.setExpiresAt(
                now.plusMillis(refreshTokenExpiration)
        );

        tokenRepository.save(refreshToken);

        return rawToken;
    }

}
