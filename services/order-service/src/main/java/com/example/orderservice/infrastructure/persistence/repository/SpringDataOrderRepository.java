package com.example.orderservice.infrastructure.persistence.repository;

import com.example.orderservice.infrastructure.persistence.entity.OrderJpaEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataOrderRepository extends JpaRepository<OrderJpaEntity, String> {

    @Override
    @EntityGraph(attributePaths = {"items", "events"})
    Optional<OrderJpaEntity> findById(String orderId);

    @EntityGraph(attributePaths = {"items", "events"})
    List<OrderJpaEntity> findByUserId(String userId);
}
