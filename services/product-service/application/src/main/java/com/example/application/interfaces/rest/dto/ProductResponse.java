package com.example.application.interfaces.rest.dto;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
public class ProductResponse {
    private String productId;
    private String name;
    private double price;
}