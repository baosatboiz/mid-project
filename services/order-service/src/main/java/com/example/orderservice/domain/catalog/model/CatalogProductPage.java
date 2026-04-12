package com.example.orderservice.domain.catalog.model;

import java.util.List;

public record CatalogProductPage(
    List<CatalogProduct> items,
    int currentPage,
    int totalPages,
    long totalElements
) {
}
