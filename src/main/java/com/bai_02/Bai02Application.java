package com.bai_02;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@SpringBootApplication
public class Bai02Application {

    public static void main(String[] args) throws Exception {

        SecureTokenService service = new SecureTokenService();

        String validToken = service.generateAccessToken("testUser");

        System.out.println("===== VALID TOKEN =====");
        System.out.println("Valid Token Status: "
                + service.validateToken(validToken));

        String fakeSecret = "12345678901234567890123456789012";

        Key attackerKey = Keys.hmacShaKeyFor(fakeSecret.getBytes());

        String forgedToken = Jwts.builder()
                .setSubject("admin")
                .setIssuedAt(new Date())
                .setExpiration(
                        Date.from(
                                Instant.now()
                                        .plus(15, ChronoUnit.MINUTES)))
                .signWith(attackerKey, SignatureAlgorithm.HS256)
                .compact();

        System.out.println("\n===== FORGED TOKEN =====");
        System.out.println("Forged Token Status: "
                + service.validateToken(forgedToken));

        Claims claims = service.getClaims(validToken);

        long remainMillis =
                claims.getExpiration().getTime()
                        - System.currentTimeMillis();

        System.out.println("\n===== WAIT TOKEN EXPIRE =====");
        System.out.println("Waiting "
                + (remainMillis / 1000)
                + " seconds...");

        Thread.sleep(remainMillis + 1000);

        System.out.println("Status After Expired: "
                + service.validateToken(validToken));
    }
}