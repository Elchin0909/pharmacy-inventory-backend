package com.example.pharmacyinventory.security;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.pharmacyinventory.entity.UserRole;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
    private final byte[] secret;
    private final long expirationSeconds;

    public JwtService(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.expiration-seconds}") long expirationSeconds
    ) {
        this.secret = secret.getBytes();
        this.expirationSeconds = expirationSeconds;
    }

    public String generateToken(UUID userId, String username, UserRole role, UUID pharmacyId) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(expirationSeconds);

        return Jwts.builder()
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .subject(username)
                .claim("userId", userId.toString())
                .claim("role", role.name())
                .claim("pharmacyId", pharmacyId == null ? null : pharmacyId.toString())
                .signWith(Keys.hmacShaKeyFor(secret))
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(secret))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isTokenValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
