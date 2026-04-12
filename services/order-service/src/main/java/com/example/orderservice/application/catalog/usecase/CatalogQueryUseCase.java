package com.example.orderservice.application.catalog.usecase;

import com.example.orderservice.interfaces.rest.dto.ProductDetailResponse;
import com.example.orderservice.interfaces.rest.dto.ProductListResult;

public interface CatalogQueryUseCase {

    ProductListResult getProducts(int page, int size, String categoryId, String query);

    ProductDetailResponse getProductById(String productId);
}
