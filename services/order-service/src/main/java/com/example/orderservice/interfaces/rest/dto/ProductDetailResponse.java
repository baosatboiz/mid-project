package com.example.orderservice.interfaces.rest.dto;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Getter
@SuperBuilder
public class ProductDetailResponse extends ProductResponse {
    private String description;
    private String categoryId;
    private List<String> images;
}