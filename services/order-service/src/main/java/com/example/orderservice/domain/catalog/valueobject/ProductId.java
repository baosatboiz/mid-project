package com.example.orderservice.domain.catalog.valueobject;

public record ProductId(String value) {

    public ProductId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("ProductId must not be blank");
        }
        value = value.trim();
    }

    public static ProductId of(String rawValue) {
        return new ProductId(rawValue);
    }
}
