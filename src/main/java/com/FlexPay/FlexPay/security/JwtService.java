package com.FlexPay.FlexPay.security;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtService {

    private final SecretKey signingKey;
    @Value("${jwt.access-token-expiration}")
    private  long EXPIRATION_TIME;


    public JwtService(@Value("${jwt.secret}") String secret) {

        byte[] keyBytes = Decoders.BASE64.decode(secret);

        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(Authentication authentication, int tokenVersion) {

        String username = authentication.getName();


        return Jwts.builder()
                .subject(username)
                .claim("tokenVersion", tokenVersion)
                .issuedAt(new Date())
                .expiration(
                        new Date(
                                System.currentTimeMillis()
                                        + EXPIRATION_TIME
                        )
                )
                .signWith(signingKey)
                .compact();
    }

    public Claims extractClaims(String token) {

        return Jwts.parser()//creates the parser
                .verifyWith(signingKey)
                .build()//configure the parser
                .parseSignedClaims(token) //parses the signing token and verifies its signature and expiry and registered claims
                .getPayload(); // returns verified token
    }

    public String extractUsername(String token) {
        return extractClaims(token).getSubject();

    }
}
