package com.example.application.security;

import com.example.application.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long accessTokenExpirationSeconds;

    public JwtService(
        @Value("${jwt.secret}") String secret,
        @Value("${jwt.access-token-expiration-seconds}") long accessTokenExpirationSeconds
    ) {
        this.secretKey = buildHmacKey(secret);
        this.accessTokenExpirationSeconds = accessTokenExpirationSeconds;
    }

    public long getAccessTokenExpirationSeconds() {
        return accessTokenExpirationSeconds;
    }

    public String generateToken(User user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(accessTokenExpirationSeconds);

        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", user.getUserId());
        payload.put("roles", user.getRoles());

        return Jwts.builder()
            .subject(user.getUsername())
            .claims(payload)
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiresAt))
            .signWith(secretKey)
            .compact();
    }

    public JwtClaims parseAndValidate(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token is empty");
        }

        try {
            Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

            String username = claims.getSubject();
            String userId = claims.get("userId") == null ? null : claims.get("userId").toString();

            List<String> roles = null;
            Object rawRoles = claims.get("roles");
            if (rawRoles instanceof List<?> list) {
                roles = list.stream().map(String::valueOf).toList();
            }

            return new JwtClaims(username, userId, roles);
        } catch (JwtException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid JWT", e);
        }
    }

    public long getExpiration(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token is empty");
        }

        try {
            Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

            Date expirationDate = claims.getExpiration();
            if (expirationDate == null) {
                throw new IllegalArgumentException("Token has no expiration");
            }

            // Return TTL in seconds (time until expiration)
            long ttl = (expirationDate.getTime() - System.currentTimeMillis()) / 1000;
            return Math.max(ttl, 0);
        } catch (JwtException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid JWT", e);
        }
    }

    private SecretKey buildHmacKey(String secret) {
        byte[] input = secret == null ? new byte[0] : secret.getBytes(StandardCharsets.UTF_8);
        byte[] normalized = sha256(input);
        return Keys.hmacShaKeyFor(normalized);
    }

    private static byte[] sha256(byte[] input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return digest.digest(input);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to initialize JWT key", e);
        }
    }

    public record JwtClaims(String username, String userId, List<String> roles) {
    }
}
