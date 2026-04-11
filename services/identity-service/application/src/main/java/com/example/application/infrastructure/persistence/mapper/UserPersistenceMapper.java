package com.example.application.infrastructure.persistence.mapper;

import com.example.application.domain.model.UserAccount;
import com.example.application.infrastructure.persistence.entity.User;

public final class UserPersistenceMapper {

    private UserPersistenceMapper() {
    }

    public static User toEntity(UserAccount domain) {
        if (domain == null) {
            return null;
        }

        return User.builder()
            .userId(domain.getUserId())
            .username(domain.getUsername())
            .email(domain.getEmail())
            .status(domain.getStatus())
            .passwordHash(domain.getPasswordHash())
            .roles(domain.getRoles())
            .build();
    }

    public static UserAccount toDomain(User entity) {
        if (entity == null) {
            return null;
        }

        return UserAccount.builder()
            .userId(entity.getUserId())
            .username(entity.getUsername())
            .email(entity.getEmail())
            .status(entity.getStatus())
            .passwordHash(entity.getPasswordHash())
            .roles(entity.getRoles())
            .build();
    }
}
