package com.example.gateway.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Set;
import java.util.List;

@Component
public class GatewayJwtAuthFilter implements GlobalFilter, Ordered {

    private static final String AUTH_USER_ID_HEADER = "X-Auth-User-Id";
    private static final String AUTH_USER_ROLES_HEADER = "X-Auth-User-Roles";
    private static final Set<String> PUBLIC_EXACT_PATHS = Set.of(
        "/health",
        "/api/v1/auth/register",
        "/api/v1/auth/login",
        "/api/v1/products"
    );

    private final SecretKey secretKey;
    private final GatewayTokenBlacklistService tokenBlacklistService;

    public GatewayJwtAuthFilter(
        @Value("${jwt.secret}") String jwtSecret,
        GatewayTokenBlacklistService tokenBlacklistService
    ) {
        this.secretKey = buildHmacKey(jwtSecret);
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        HttpHeaders requestHeaders = exchange.getRequest().getHeaders();

        // Prevent client-side spoofing of internal auth context headers.
        if (containsAuthContextHeader(requestHeaders)) {
            return reject(exchange, HttpStatus.FORBIDDEN);
        }

        String token = extractBearerToken(requestHeaders.getFirst(HttpHeaders.AUTHORIZATION));
        if (token == null) {
            if (!isPublicPath(path)) {
                return reject(exchange, HttpStatus.UNAUTHORIZED);
            }
            return chain.filter(exchange);
        }

        Claims claims;
        try {
            claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        } catch (JwtException | IllegalArgumentException ex) {
            return reject(exchange, HttpStatus.UNAUTHORIZED);
        }

        String userId = claims.get("userId") == null ? null : String.valueOf(claims.get("userId"));
        String roles = normalizeRoles(claims.get("roles"));

        if (userId == null || userId.isBlank()) {
            return reject(exchange, HttpStatus.UNAUTHORIZED);
        }

        return tokenBlacklistService.isTokenBlacklisted(claims.getId())
            .flatMap(isBlacklisted -> {
                if (isBlacklisted) {
                    return reject(exchange, HttpStatus.UNAUTHORIZED);
                }

                ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                    .headers(headers -> {
                        headers.remove(AUTH_USER_ID_HEADER);
                        headers.remove(AUTH_USER_ROLES_HEADER);
                        headers.set(AUTH_USER_ID_HEADER, userId);
                        headers.set(AUTH_USER_ROLES_HEADER, roles);
                    })
                    .build();

                return chain.filter(exchange.mutate().request(mutatedRequest).build());
            })
            .onErrorResume(ex -> reject(exchange, HttpStatus.UNAUTHORIZED));
    }

    @Override
    public int getOrder() {
        return -100;
    }

    private String extractBearerToken(String authorizationHeader) {
        if (authorizationHeader == null) {
            return null;
        }

        String prefix = "Bearer ";
        if (!authorizationHeader.startsWith(prefix)) {
            return null;
        }

        String token = authorizationHeader.substring(prefix.length()).trim();
        return token.isBlank() ? null : token;
    }

    private String normalizeRoles(Object rawRoles) {
        if (!(rawRoles instanceof List<?> roleList) || roleList.isEmpty()) {
            return "";
        }

        return roleList.stream()
            .map(String::valueOf)
            .filter(value -> !value.isBlank())
            .reduce((left, right) -> left + "," + right)
            .orElse("");
    }

    private SecretKey buildHmacKey(String secret) {
        byte[] input = secret == null ? new byte[0] : secret.getBytes(StandardCharsets.UTF_8);
        byte[] normalized = sha256(input);
        return Keys.hmacShaKeyFor(normalized);
    }

    private byte[] sha256(byte[] input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return digest.digest(input);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to initialize JWT key", ex);
        }
    }

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }

    private boolean containsAuthContextHeader(HttpHeaders headers) {
        for (String headerName : headers.keySet()) {
            if (AUTH_USER_ID_HEADER.equalsIgnoreCase(headerName) || AUTH_USER_ROLES_HEADER.equalsIgnoreCase(headerName)) {
                return true;
            }
        }
        return false;
    }

    private boolean isPublicPath(String path) {
        if (PUBLIC_EXACT_PATHS.contains(path)) {
            return true;
        }

        return path.startsWith("/api/v1/products/");
    }
}
