package com.example.application.controller;

import com.example.application.dto.ApiResponse;
import com.example.application.dto.ProductDetailResponse;
import com.example.application.dto.ProductListResult;
import com.example.application.dto.ProductRequest;
import com.example.application.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ProductListResult>> getProducts(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(required = false) String categoryId,
        @RequestParam(required = false, name = "q") String query
    ) {
        ProductListResult result = productService.getProducts(page, size, categoryId, query);
        return ResponseEntity.ok(success(result));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> getProduct(@PathVariable String productId) {
        ProductDetailResponse result = productService.getProductById(productId);
        return ResponseEntity.ok(success(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductDetailResponse>> create(@Valid @RequestBody ProductRequest request) {
        ProductDetailResponse result = productService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(success(result));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> update(
        @PathVariable String productId,
        @Valid @RequestBody ProductRequest request
    ) {
        ProductDetailResponse result = productService.update(productId, request);
        return ResponseEntity.ok(success(result));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<Object>> delete(@PathVariable String productId) {
        productService.softDelete(productId);
        return ResponseEntity.ok(success(null));
    }

    private <T> ApiResponse<T> success(T result) {
        return ApiResponse.<T>builder()
            .code(1000)
            .message("Operation successful")
            .result(result)
            .build();
    }
}
