package com.example.application.application.catalog.query;

import java.util.List;

public record CatalogProductDetailView(
    String productId,
    String name,
    double price,
    String description,
    String categoryId,
    List<String> images
) {
}
