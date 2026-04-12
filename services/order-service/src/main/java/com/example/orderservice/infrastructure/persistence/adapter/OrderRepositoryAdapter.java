package com.example.orderservice.infrastructure.persistence.adapter;

import com.example.orderservice.domain.model.Order;
import com.example.orderservice.domain.repository.OrderRepository;
import com.example.orderservice.infrastructure.persistence.mapper.OrderPersistenceMapper;
import com.example.orderservice.infrastructure.persistence.repository.SpringDataOrderRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepository {

    private final SpringDataOrderRepository springDataOrderRepository;
    private final OrderPersistenceMapper orderPersistenceMapper;

    @Override
    public Order save(Order order) {
        return orderPersistenceMapper.toDomain(
                springDataOrderRepository.save(orderPersistenceMapper.toJpaEntity(order))
        );
    }

    @Override
    public Optional<Order> findById(String orderId) {
        return springDataOrderRepository.findById(orderId)
                .map(orderPersistenceMapper::toDomain);
    }

    @Override
    public List<Order> findByUserId(String userId) {
        return springDataOrderRepository.findByUserId(userId).stream()
                .map(orderPersistenceMapper::toDomain)
                .toList();
    }
}
