package com.example.orderservice.infrastructure.persistence.jpa.repository;

import com.example.orderservice.infrastructure.persistence.jpa.entity.ProductImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductImageJpaRepository extends JpaRepository<ProductImageEntity, Long> {
    void deleteByProduct_ProductId(String productId);

    List<ProductImageEntity> findByProduct_ProductId(String productId);
}