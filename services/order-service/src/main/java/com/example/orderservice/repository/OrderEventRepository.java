package com.example.orderservice.repository;

import com.example.orderservice.entity.OrderEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderEventRepository extends JpaRepository<OrderEvent, Long> {
    List<OrderEvent> findByOrder_OrderIdOrderByCreatedAtAsc(String orderId);
}
