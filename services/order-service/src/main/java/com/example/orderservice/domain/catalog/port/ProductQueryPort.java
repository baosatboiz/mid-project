package com.example.orderservice.domain.catalog.port;

import com.example.orderservice.domain.catalog.model.CatalogProduct;
import com.example.orderservice.domain.catalog.model.CatalogProductPage;
import com.example.orderservice.domain.catalog.valueobject.ProductId;

import java.util.Optional;

public interface ProductQueryPort {

    CatalogProductPage search(int page, int size, String categoryId, String query);

    Optional<CatalogProduct> findByProductId(ProductId productId);
}
