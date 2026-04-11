package com.example.application.infrastructure.catalog.persistence;

import com.example.application.domain.catalog.model.CatalogProduct;
import com.example.application.domain.catalog.model.CatalogProductPage;
import com.example.application.domain.catalog.port.ProductQueryPort;
import com.example.application.domain.catalog.valueobject.Price;
import com.example.application.domain.catalog.valueobject.ProductId;
import com.example.application.infrastructure.persistence.jpa.entity.ProductEntity;
import com.example.application.infrastructure.persistence.jpa.entity.ProductImageEntity;
import com.example.application.infrastructure.persistence.jpa.repository.ProductJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ProductQueryPersistenceAdapter implements ProductQueryPort {

    private final ProductJpaRepository productRepository;

    public ProductQueryPersistenceAdapter(ProductJpaRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public CatalogProductPage search(int page, int size, String categoryId, String query) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<ProductEntity> resultPage = productRepository.search(categoryId, query, pageable);

        List<CatalogProduct> items = resultPage.getContent().stream()
            .map(this::toCatalogProductForList)
            .toList();

        return new CatalogProductPage(items, page, resultPage.getTotalPages(), resultPage.getTotalElements());
    }

    @Override
    public Optional<CatalogProduct> findByProductId(ProductId productId) {
        return productRepository.findByProductIdAndIsDeletedFalse(productId.value())
            .map(this::toCatalogProductForDetail);
    }

    private CatalogProduct toCatalogProductForList(ProductEntity product) {
        return new CatalogProduct(
            ProductId.of(product.getProductId()),
            product.getName(),
            Price.of(product.getPrice()),
            null,
            null,
            List.of()
        );
    }

    private CatalogProduct toCatalogProductForDetail(ProductEntity product) {
        List<String> images = product.getImages().stream().map(ProductImageEntity::getImageUrl).toList();

        return new CatalogProduct(
            ProductId.of(product.getProductId()),
            product.getName(),
            Price.of(product.getPrice()),
            product.getDescription(),
            product.getCategory().getCategoryId(),
            images
        );
    }
}
