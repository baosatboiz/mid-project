package com.example.orderservice.interfaces.rest.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PaginationResult {
    private int currentPage;
    private int totalPages;
    private long totalElements;
}