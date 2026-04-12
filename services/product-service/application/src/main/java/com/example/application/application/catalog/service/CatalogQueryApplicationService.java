package com.example.application.application.catalog.service;

import com.example.application.application.common.AppException;
import com.example.application.application.catalog.query.CatalogPaginationView;
import com.example.application.application.catalog.query.CatalogProductDetailView;
import com.example.application.application.catalog.query.CatalogProductListView;
import com.example.application.application.catalog.query.CatalogProductView;
import com.example.application.application.catalog.usecase.CatalogQueryUseCase;
import com.example.application.domain.catalog.model.CatalogProduct;
import com.example.application.domain.catalog.model.CatalogProductPage;
import com.example.application.domain.catalog.port.ProductQueryPort;
import com.example.application.domain.catalog.valueobject.ProductId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CatalogQueryApplicationService implements CatalogQueryUseCase {

    private final ProductQueryPort productQueryPort;

    public CatalogQueryApplicationService(ProductQueryPort productQueryPort) {
        this.productQueryPort = productQueryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public CatalogProductListView getProducts(int page, int size, String categoryId, String query) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.max(size, 1);

        CatalogProductPage productPage = productQueryPort.search(safePage, safeSize, normalize(categoryId), normalize(query));
        List<CatalogProductView> data = productPage.items().stream().map(this::toProductResponse).toList();

        return new CatalogProductListView(
            data,
            new CatalogPaginationView(
                productPage.currentPage(),
                productPage.totalPages(),
                productPage.totalElements()
            )
        );
    }

    @Override
    @Transactional(readOnly = true)
    public CatalogProductDetailView getProductById(String productId) {
        CatalogProduct product = productQueryPort.findByProductId(ProductId.of(productId))
            .orElseThrow(() -> new AppException(6001, "Product not found"));
        return toProductDetailResponse(product);
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.trim();
    }

    private CatalogProductView toProductResponse(CatalogProduct product) {
        return new CatalogProductView(
            product.productId().value(),
            product.name(),
            product.price().amount()
        );
    }

    private CatalogProductDetailView toProductDetailResponse(CatalogProduct product) {
        return new CatalogProductDetailView(
            product.productId().value(),
            product.name(),
            product.price().amount(),
            product.description(),
            product.categoryId(),
            product.images()
        );
    }
}
