package com.example.application.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAccount {
    private String userId;
    private String username;
    private String email;
    private String status;
    private String passwordHash;

    @Builder.Default
    private List<String> roles = new ArrayList<>();
}
