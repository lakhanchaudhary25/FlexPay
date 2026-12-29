package com.FlexPay.FlexPay.security;
import com.FlexPay.FlexPay.dto.response.LoginResponse;
import com.FlexPay.FlexPay.entities.RefreshToken;
import com.FlexPay.FlexPay.entities.User;
import com.FlexPay.FlexPay.enums.AccountStatus;
import com.FlexPay.FlexPay.exception.TokenExpiredException;
import com.FlexPay.FlexPay.exception.TokenNotFoundException;
import com.FlexPay.FlexPay.exception.TokenReuseException;
import com.FlexPay.FlexPay.exception.UserBlockedException;
import com.FlexPay.FlexPay.mapper.UserMapper;
import com.FlexPay.FlexPay.repository.RefreshTokenRepository;
import org.springframework.transaction.annotation.Transactional;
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
    private final UserMapper mapper;
    private final JwtService jwtService;
    private final TokenFamilyRevocationService tokenFamilyRevocationService;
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

    @Transactional
    public void revokeAllForUser(Long userId) {
        tokenRepository.revokeActiveTokensByUserId(userId, Instant.now());
    }

    public RefreshToken validateRefreshToken(String rawToken){

        String hashToken = hashToken(rawToken);

        RefreshToken token = tokenRepository.findByTokenHashForUpdate(hashToken).
                orElseThrow(()-> new TokenNotFoundException("Invalid Refresh Token"));

        if (!token.getExpiresAt().isAfter(Instant.now())) {
            throw new TokenExpiredException("Refresh token expired");
        }

        if (token.getRevokedAt() != null) {
            tokenFamilyRevocationService.revokeTokenFamily(
                    token.getFamilyId()
            );

            throw new TokenReuseException("Refresh token already used");
        }
         User user = token.getUser();

        if(user.getAccountStatus()!= AccountStatus.ACTIVE){
             throw new UserBlockedException("the User is Blocked");
        }

        return token;


    }

   @Transactional
    public LoginResponse rotateRefreshToken(String rawToken){

        RefreshToken token = validateRefreshToken(rawToken);
        token.setRevokedAt(Instant.now());
        User user = token.getUser();
        String accessToken = jwtService.generateToken(user.getEmail(),user.getTokenVersion());
        String refreshToken = createRefreshToken(user, token.getFamilyId());
        return mapper.toLoginResponse(refreshToken,accessToken,"Bearer","New Tokens Generated");
    }




}
