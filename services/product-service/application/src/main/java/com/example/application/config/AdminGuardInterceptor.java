package com.example.application.config;

import com.example.application.exception.AppException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;

@Component
public class AdminGuardInterceptor implements HandlerInterceptor {

    private static final String AUTH_USER_ID_HEADER = "X-Auth-User-Id";
    private static final String AUTH_USER_ROLES_HEADER = "X-Auth-User-Roles";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String method = request.getMethod();
        String path = request.getRequestURI();

        if (!path.startsWith("/api/v1/products")) {
            return true;
        }

        if (HttpMethod.POST.matches(method) || HttpMethod.PUT.matches(method) || HttpMethod.DELETE.matches(method)) {
            String userId = request.getHeader(AUTH_USER_ID_HEADER);
            String rolesHeader = request.getHeader(AUTH_USER_ROLES_HEADER);

            if (userId == null || userId.isBlank() || rolesHeader == null || rolesHeader.isBlank()) {
                throw new AppException(4031, "Forbidden");
            }

            if (!hasAdminOrSellerRole(rolesHeader)) {
                throw new AppException(4031, "Forbidden");
            }
        }

        return true;
    }

    private boolean hasAdminOrSellerRole(String rolesHeader) {
        if (rolesHeader == null || rolesHeader.isBlank()) {
            return false;
        }

        List<String> roleList = List.of(rolesHeader.split(","));
        for (String role : roleList) {
            String normalizedRole = role.trim();
            if ("ADMIN".equalsIgnoreCase(normalizedRole) || "SELLER".equalsIgnoreCase(normalizedRole)) {
                return true;
            }
        }

        return false;
    }
}
