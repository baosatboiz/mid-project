package com.example.orderservice.infrastructure.persistence.jpa.repository;

import com.example.orderservice.infrastructure.persistence.jpa.entity.ProductEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductJpaRepository extends JpaRepository<ProductEntity, String> {
    @Query("""
        select p from ProductEntity p
        where p.isDeleted = false
          and (:categoryId = '' or p.category.categoryId = :categoryId)
          and (:q = '' or lower(p.name) like concat('%', lower(:q), '%'))
        """)
    Page<ProductEntity> search(@Param("categoryId") String categoryId, @Param("q") String q, Pageable pageable);

    @EntityGraph(attributePaths = {"category", "images"})
    Optional<ProductEntity> findByProductIdAndIsDeletedFalse(String productId);
}
