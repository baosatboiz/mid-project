package com.example.application.domain.catalog.model;

import com.example.application.domain.catalog.valueobject.Price;
import com.example.application.domain.catalog.valueobject.ProductId;

import java.util.List;

public record CatalogProduct(
    ProductId productId,
    String name,
    Price price,
    String description,
    String categoryId,
    List<String> images
) {
}
