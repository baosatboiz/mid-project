package com.example.orderservice.repository;

import com.example.orderservice.entity.OrderEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderEventRepository extends JpaRepository<OrderEvent, Long> {
    List<OrderEvent> findByOrder_OrderIdOrderByCreatedAtAsc(String orderId);
}
