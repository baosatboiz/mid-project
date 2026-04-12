package com.example.orderservice.application.auth;

import java.util.Set;

public record AuthenticatedUserContext(String userId, Set<String> roles) {

    public AuthenticatedUserContext {
        userId = userId == null ? null : userId.trim();
        roles = roles == null ? Set.of() : Set.copyOf(roles);
    }

    public boolean isAdmin() {
        return roles.contains("ADMIN");
    }
}
