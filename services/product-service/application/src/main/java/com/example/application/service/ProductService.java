package com.example.application.service;

import com.example.application.dto.PaginationResult;
import com.example.application.dto.ProductDetailResponse;
import com.example.application.dto.ProductListResult;
import com.example.application.dto.ProductRequest;
import com.example.application.dto.ProductResponse;
import com.example.application.entity.Category;
import com.example.application.entity.Product;
import com.example.application.entity.ProductImage;
import com.example.application.exception.AppException;
import com.example.application.repository.CategoryRepository;
import com.example.application.repository.ProductImageRepository;
import com.example.application.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductImageRepository productImageRepository;

    public ProductService(
        ProductRepository productRepository,
        CategoryRepository categoryRepository,
        ProductImageRepository productImageRepository
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.productImageRepository = productImageRepository;
    }

    @Transactional(readOnly = true)
    public ProductListResult getProducts(int page, int size, String categoryId, String q) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.max(size, 1);

        Pageable pageable = PageRequest.of(safePage - 1, safeSize);
        Page<Product> resultPage = productRepository.search(normalize(categoryId), normalize(q), pageable);

        List<ProductResponse> data = resultPage.getContent().stream().map(this::toProductResponse).toList();

        return ProductListResult.builder()
            .data(data)
            .pagination(PaginationResult.builder()
                .currentPage(safePage)
                .totalPages(resultPage.getTotalPages())
                .totalElements(resultPage.getTotalElements())
                .build())
            .build();
    }

    @Transactional(readOnly = true)
    public ProductDetailResponse getProductById(String productId) {
        Product product = productRepository.findByProductIdAndIsDeletedFalse(productId)
            .orElseThrow(() -> new AppException(6001, "Product not found"));
        return toProductDetailResponse(product);
    }

    @Transactional
    public ProductDetailResponse create(ProductRequest request) {
        Category category = getValidCategory(request.getCategoryId());

        Product product = new Product();
        product.setProductId("prod_" + UUID.randomUUID());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setDeleted(false);
        product.setCategory(category);

        Product saved = productRepository.save(product);
        replaceImages(saved, request.getImages());

        return getProductById(saved.getProductId());
    }

    @Transactional
    public ProductDetailResponse update(String productId, ProductRequest request) {
        Product product = productRepository.findByProductIdAndIsDeletedFalse(productId)
            .orElseThrow(() -> new AppException(6001, "Product not found"));

        Category category = getValidCategory(request.getCategoryId());

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(category);

        Product saved = productRepository.save(product);
        replaceImages(saved, request.getImages());

        return getProductById(saved.getProductId());
    }

    @Transactional
    public void softDelete(String productId) {
        Product product = productRepository.findByProductIdAndIsDeletedFalse(productId)
            .orElseThrow(() -> new AppException(6001, "Product not found"));
        product.setDeleted(true);
        productRepository.save(product);
    }

    private Category getValidCategory(String categoryId) {
        return categoryRepository.findById(categoryId)
            .orElseThrow(() -> new AppException(6002, "Invalid category"));
    }

    private void replaceImages(Product product, List<String> images) {
        productImageRepository.deleteByProduct_ProductId(product.getProductId());
        if (images == null) {
            return;
        }

        for (String imageUrl : images) {
            if (imageUrl == null || imageUrl.isBlank()) {
                continue;
            }
            if (!isSupportedImage(imageUrl)) {
                throw new AppException(6004, "Unsupported image format");
            }
            ProductImage image = new ProductImage();
            image.setProduct(product);
            image.setImageUrl(imageUrl);
            productImageRepository.save(image);
        }
    }

    private boolean isSupportedImage(String imageUrl) {
        String lower = imageUrl.toLowerCase();
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") || lower.endsWith(".webp") || lower.startsWith("http");
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.trim();
    }

    private ProductResponse toProductResponse(Product product) {
        return ProductResponse.builder()
            .productId(product.getProductId())
            .name(product.getName())
            .price(product.getPrice())
            .stock(product.getStock())
            .build();
    }

    private ProductDetailResponse toProductDetailResponse(Product product) {
        List<String> images = product.getImages().stream().map(ProductImage::getImageUrl).toList();

        return ProductDetailResponse.builder()
            .productId(product.getProductId())
            .name(product.getName())
            .price(product.getPrice())
            .stock(product.getStock())
            .description(product.getDescription())
            .categoryId(product.getCategory().getCategoryId())
            .images(images)
            .build();
    }
}
