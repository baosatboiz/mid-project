package com.example.application.repository;

import com.example.application.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, String> {
    @Query("""
        select p from Product p
        where p.isDeleted = false
          and (:categoryId = '' or p.category.categoryId = :categoryId)
          and (:q = '' or lower(p.name) like concat('%', lower(:q), '%'))
        """)
    Page<Product> search(@Param("categoryId") String categoryId, @Param("q") String q, Pageable pageable);

    @EntityGraph(attributePaths = {"category", "images"})
    Optional<Product> findByProductIdAndIsDeletedFalse(String productId);
}
