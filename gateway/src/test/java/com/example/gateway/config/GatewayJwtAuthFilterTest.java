package com.example.gateway.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class GatewayJwtAuthFilterTest {

    private static final String SECRET = "gateway-test-secret";

    private final GatewayJwtAuthFilter gatewayJwtAuthFilter = new GatewayJwtAuthFilter(SECRET);

    @Test
    void shouldInjectAuthHeadersForValidJwt() {
        String token = buildToken("user-1", List.of("CUSTOMER", "ADMIN"));
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/orders")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build()
        );
        AtomicReference<String> capturedUserId = new AtomicReference<>();
        AtomicReference<String> capturedRoles = new AtomicReference<>();
        GatewayFilterChain chain = innerExchange -> {
            capturedUserId.set(innerExchange.getRequest().getHeaders().getFirst("X-Auth-User-Id"));
            capturedRoles.set(innerExchange.getRequest().getHeaders().getFirst("X-Auth-User-Roles"));
            return Mono.empty();
        };

        gatewayJwtAuthFilter.filter(exchange, chain).block();

        assertNull(exchange.getResponse().getStatusCode());
        assertEquals("user-1", capturedUserId.get());
        assertEquals("CUSTOMER,ADMIN", capturedRoles.get());
    }

    @Test
    void shouldRejectSpoofedAuthHeadersFromClient() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/orders")
                        .header("X-Auth-User-Id", "spoofed")
                        .build()
        );
        AtomicBoolean chainCalled = new AtomicBoolean(false);
        GatewayFilterChain chain = innerExchange -> {
            chainCalled.set(true);
            return Mono.empty();
        };

        gatewayJwtAuthFilter.filter(exchange, chain).block();

        assertEquals(HttpStatus.FORBIDDEN, exchange.getResponse().getStatusCode());
        assertFalse(chainCalled.get());
    }

    @Test
    void shouldRejectProtectedRouteWithoutBearerToken() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/orders").build()
        );
        AtomicBoolean chainCalled = new AtomicBoolean(false);
        GatewayFilterChain chain = innerExchange -> {
            chainCalled.set(true);
            return Mono.empty();
        };

        gatewayJwtAuthFilter.filter(exchange, chain).block();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        assertFalse(chainCalled.get());
    }

    private String buildToken(String userId, List<String> roles) {
        return Jwts.builder()
                .claim("userId", userId)
                .claim("roles", roles)
                .signWith(secretKey())
                .compact();
    }

    private SecretKey secretKey() {
        byte[] secretBytes = SECRET.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(sha256(secretBytes));
    }

    private byte[] sha256(byte[] input) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(input);
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to hash JWT secret", exception);
        }
    }
}
