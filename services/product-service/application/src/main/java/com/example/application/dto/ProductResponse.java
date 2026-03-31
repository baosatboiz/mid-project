package com.example.application.dto;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
public class ProductResponse {
    private String productId;
    private String name;
    private double price;
    private int stock;
}
