package com.example.orderservice.interfaces.rest;

import com.example.orderservice.application.catalog.usecase.CatalogQueryUseCase;
import com.example.orderservice.interfaces.rest.dto.ApiResponse;
import com.example.orderservice.interfaces.rest.dto.ProductDetailResponse;
import com.example.orderservice.interfaces.rest.dto.ProductListResult;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
        ProductListResult result = catalogQueryUseCase.getProducts(page, size, categoryId, query);
        return ResponseEntity.ok(success(result));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> getProduct(@PathVariable String productId) {
        ProductDetailResponse result = catalogQueryUseCase.getProductById(productId);
        return ResponseEntity.ok(success(result));
    }

    private <T> ApiResponse<T> success(T result) {
        return ApiResponse.<T>builder()
            .code(1000)
            .message("Operation successful")
            .result(result)
            .build();
    }
}
