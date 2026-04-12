package com.example.orderservice.infrastructure.persistence.jpa.repository;

import com.example.orderservice.infrastructure.persistence.jpa.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryJpaRepository extends JpaRepository<CategoryEntity, String> {
}