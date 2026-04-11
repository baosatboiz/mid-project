package com.example.application.domain.catalog.port;

import com.example.application.domain.catalog.model.CatalogProduct;
import com.example.application.domain.catalog.model.CatalogProductPage;
import com.example.application.domain.catalog.valueobject.ProductId;

import java.util.Optional;

public interface ProductQueryPort {

    CatalogProductPage search(int page, int size, String categoryId, String query);

    Optional<CatalogProduct> findByProductId(ProductId productId);
}
