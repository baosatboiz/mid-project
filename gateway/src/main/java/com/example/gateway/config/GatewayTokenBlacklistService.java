package com.example.gateway.config;

import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class GatewayTokenBlacklistService {

    private static final String BLACKLIST_PREFIX = "token:jti:blacklist:";

    private final ReactiveStringRedisTemplate redisTemplate;

    public GatewayTokenBlacklistService(ReactiveStringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public Mono<Boolean> isTokenBlacklisted(String jti) {
        if (jti == null || jti.isBlank()) {
            return Mono.just(false);
        }

        return redisTemplate.hasKey(BLACKLIST_PREFIX + jti)
            .map(Boolean.TRUE::equals)
            .defaultIfEmpty(false);
    }
}
