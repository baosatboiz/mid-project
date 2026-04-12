package com.example.application.interfaces.rest;

import com.example.application.application.catalog.query.CatalogProductDetailView;
import com.example.application.application.catalog.query.CatalogProductListView;
import com.example.application.application.catalog.query.CatalogProductView;
import com.example.application.application.catalog.usecase.CatalogQueryUseCase;
import com.example.application.interfaces.rest.dto.ApiResponse;
import com.example.application.interfaces.rest.dto.PaginationResult;
import com.example.application.interfaces.rest.dto.ProductDetailResponse;
import com.example.application.interfaces.rest.dto.ProductListResult;
import com.example.application.interfaces.rest.dto.ProductResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final CatalogQueryUseCase catalogQueryUseCase;

    public ProductController(CatalogQueryUseCase catalogQueryUseCase) {
        this.catalogQueryUseCase = catalogQueryUseCase;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ProductListResult>> getProducts(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(required = false) String categoryId,
        @RequestParam(required = false, name = "q") String query
    ) {
        CatalogProductListView result = catalogQueryUseCase.getProducts(page, size, categoryId, query);
        return ResponseEntity.ok(success(toProductListResult(result)));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> getProduct(@PathVariable String productId) {
        CatalogProductDetailView result = catalogQueryUseCase.getProductById(productId);
        return ResponseEntity.ok(success(toProductDetailResponse(result)));
    }

    private ProductListResult toProductListResult(CatalogProductListView result) {
        List<ProductResponse> data = result.data().stream().map(this::toProductResponse).toList();
        return ProductListResult.builder()
            .data(data)
            .pagination(PaginationResult.builder()
                .currentPage(result.pagination().currentPage())
                .totalPages(result.pagination().totalPages())
                .totalElements(result.pagination().totalElements())
                .build())
            .build();
    }

    private ProductResponse toProductResponse(CatalogProductView product) {
        return ProductResponse.builder()
            .productId(product.productId())
            .name(product.name())
            .price(product.price())
            .build();
    }

    private ProductDetailResponse toProductDetailResponse(CatalogProductDetailView result) {
        return ProductDetailResponse.builder()
            .productId(result.productId())
            .name(result.name())
            .price(result.price())
            .description(result.description())
            .categoryId(result.categoryId())
            .images(result.images())
            .build();
    }

    private <T> ApiResponse<T> success(T result) {
        return ApiResponse.<T>builder()
            .code(1000)
            .message("Operation successful")
            .result(result)
            .build();
    }
}
