package com.bai_02;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

public class SecureTokenService {
    private static final long ACCESS_TOKEN_EXPIRATION_MINUTES = 15;

    private final Key signingKey;

    public SecureTokenService() {
        String secret = System.getenv("JWT_SECRET_KEY");

        if (secret == null || secret.length() < 32) {
            throw new RuntimeException("JWT_SECRET_KEY phải có ít nhất 32 ký tự");
        }

        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateAccessToken(String username) {
        Instant now = Instant.now();
        Instant expiry = now.plus(ACCESS_TOKEN_EXPIRATION_MINUTES, ChronoUnit.MINUTES);

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(signingKey)
                    .build()
                    .parseClaimsJws(token);

            return true;
        } catch (ExpiredJwtException e) {
            System.out.println("[LOG] Token hết hạn");
            return false;
        } catch (Exception e) {
            System.out.println("[LOG] Token không hợp lệ hoặc bị giả mạo");
            return false;
        }
    }

    public Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
