package com.example.orderservice.domain.catalog.valueobject;

public record Price(double amount) {

    public Price {
        if (amount < 0) {
            throw new IllegalArgumentException("Price must be non-negative");
        }
    }

    public static Price of(double amount) {
        return new Price(amount);
    }
}
