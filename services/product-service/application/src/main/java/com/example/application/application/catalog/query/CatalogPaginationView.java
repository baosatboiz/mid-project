package com.example.application.application.catalog.query;

public record CatalogPaginationView(
    int currentPage,
    int totalPages,
    long totalElements
) {
}
