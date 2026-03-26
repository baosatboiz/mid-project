package com.example.application.dto;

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
public class UserResult {
    private String userId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String status;

    @Builder.Default
    private List<String> roles = new ArrayList<>();
}

