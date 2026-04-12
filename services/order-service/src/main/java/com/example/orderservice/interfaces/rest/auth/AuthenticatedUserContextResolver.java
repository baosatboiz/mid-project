package com.example.orderservice.interfaces.rest.auth;

import com.example.orderservice.application.auth.AuthenticatedUserContext;
import com.example.orderservice.application.exception.ApplicationError;
import com.example.orderservice.application.exception.ApplicationException;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class AuthenticatedUserContextResolver {

    public static final String AUTH_USER_ID_HEADER = "X-Auth-User-Id";
    public static final String AUTH_USER_ROLES_HEADER = "X-Auth-User-Roles";

    public AuthenticatedUserContext requireAuthenticated(String userIdHeader, String rolesHeader) {
        if (userIdHeader == null || userIdHeader.isBlank()) {
            throw new ApplicationException(ApplicationError.UNAUTHORIZED);
        }

        return new AuthenticatedUserContext(userIdHeader, parseRoles(rolesHeader));
    }

    private Set<String> parseRoles(String rolesHeader) {
        if (rolesHeader == null || rolesHeader.isBlank()) {
            return Set.of();
        }

        return Arrays.stream(rolesHeader.split(","))
                .map(String::trim)
                .filter(role -> !role.isBlank())
                .map(String::toUpperCase)
                .collect(Collectors.toUnmodifiableSet());
    }
}
