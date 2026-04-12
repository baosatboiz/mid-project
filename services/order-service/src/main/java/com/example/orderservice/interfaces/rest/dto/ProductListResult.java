package com.example.orderservice.interfaces.rest.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ProductListResult {
    private List<ProductResponse> data;
    private PaginationResult pagination;
}