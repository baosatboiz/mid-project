package com.example.orchestrationservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(Integer code, String message, T result) {

    public static <T> ApiResponse<T> success(T result) {
        return new ApiResponse<>(1000, "Operation successful", result);
    }

    public static ApiResponse<Object> error(Integer code, String message) {
        return new ApiResponse<>(code, message, null);
    }
}
