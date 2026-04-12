package com.example.application.application.catalog.usecase;

import com.example.application.application.catalog.query.CatalogProductDetailView;
import com.example.application.application.catalog.query.CatalogProductListView;

public interface CatalogQueryUseCase {

    CatalogProductListView getProducts(int page, int size, String categoryId, String query);

    CatalogProductDetailView getProductById(String productId);
}
