package com.example.application.mapper;

import com.example.application.dto.UserResult;
import com.example.application.entity.User;

import java.util.ArrayList;
import java.util.List;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserResult toUserResult(User user) {
        if (user == null) {
            return null;
        }

        List<String> roles = user.getRoles() == null ? new ArrayList<>() : user.getRoles();

        return UserResult.builder()
            .userId(user.getUserId())
            .username(user.getUsername())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .status(user.getStatus())
            .roles(roles)
            .build();
    }
}

