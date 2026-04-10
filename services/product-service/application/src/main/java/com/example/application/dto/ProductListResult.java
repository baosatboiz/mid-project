package com.example.application.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ProductListResult {
    private List<ProductResponse> data;
    private PaginationResult pagination;
}
