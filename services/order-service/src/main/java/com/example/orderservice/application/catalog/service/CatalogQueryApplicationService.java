package com.example.orderservice.application.catalog.service;

import com.example.orderservice.application.catalog.usecase.CatalogQueryUseCase;
import com.example.orderservice.application.exception.ApplicationError;
import com.example.orderservice.application.exception.ApplicationException;
import com.example.orderservice.domain.catalog.model.CatalogProduct;
import com.example.orderservice.domain.catalog.model.CatalogProductPage;
import com.example.orderservice.domain.catalog.port.ProductQueryPort;
import com.example.orderservice.domain.catalog.valueobject.ProductId;
import com.example.orderservice.interfaces.rest.dto.PaginationResult;
import com.example.orderservice.interfaces.rest.dto.ProductDetailResponse;
import com.example.orderservice.interfaces.rest.dto.ProductListResult;
import com.example.orderservice.interfaces.rest.dto.ProductResponse;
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
    public ProductListResult getProducts(int page, int size, String categoryId, String query) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.max(size, 1);

        CatalogProductPage productPage = productQueryPort.search(safePage, safeSize, normalize(categoryId), normalize(query));
        List<ProductResponse> data = productPage.items().stream().map(this::toProductResponse).toList();

        return ProductListResult.builder()
            .data(data)
            .pagination(PaginationResult.builder()
                .currentPage(productPage.currentPage())
                .totalPages(productPage.totalPages())
                .totalElements(productPage.totalElements())
                .build())
            .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDetailResponse getProductById(String productId) {
        CatalogProduct product = productQueryPort.findByProductId(ProductId.of(productId))
            .orElseThrow(() -> new ApplicationException(ApplicationError.ORDER_NOT_FOUND));
        return toProductDetailResponse(product);
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.trim();
    }

    private ProductResponse toProductResponse(CatalogProduct product) {
        return ProductResponse.builder()
            .productId(product.productId().value())
            .name(product.name())
            .price(product.price().amount())
            .build();
    }

    private ProductDetailResponse toProductDetailResponse(CatalogProduct product) {
        return ProductDetailResponse.builder()
            .productId(product.productId().value())
            .name(product.name())
            .price(product.price().amount())
            .description(product.description())
            .categoryId(product.categoryId())
            .images(product.images())
            .build();
    }
}
