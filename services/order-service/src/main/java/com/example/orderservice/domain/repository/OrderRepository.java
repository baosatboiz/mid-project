package com.example.orderservice.domain.repository;

import com.example.orderservice.domain.model.Order;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(String orderId);

    List<Order> findByUserId(String userId);
}
