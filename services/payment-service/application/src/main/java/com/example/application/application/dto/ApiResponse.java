package com.example.application.application.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApiResponse<T> {
    private int code;
    private String message;
    private T result;
}
