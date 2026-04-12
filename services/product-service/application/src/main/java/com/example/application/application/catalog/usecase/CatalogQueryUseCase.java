package com.example.application.application.catalog.usecase;

import com.example.application.interfaces.rest.dto.ProductDetailResponse;
import com.example.application.interfaces.rest.dto.ProductListResult;

public interface CatalogQueryUseCase {

    ProductListResult getProducts(int page, int size, String categoryId, String query);

    ProductDetailResponse getProductById(String productId);
}
