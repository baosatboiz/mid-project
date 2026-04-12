package com.example.orderservice.domain.catalog.model;

import com.example.orderservice.domain.catalog.valueobject.Price;
import com.example.orderservice.domain.catalog.valueobject.ProductId;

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
