package com.example.application.repository;

import com.example.application.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
    void deleteByProduct_ProductId(String productId);

    List<ProductImage> findByProduct_ProductId(String productId);
}
