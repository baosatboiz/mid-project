package com.example.orderservice.application.usecase;

import com.example.orderservice.application.mapper.OrderApplicationMapper;
import com.example.orderservice.application.result.OrderResult;
import com.example.orderservice.domain.repository.OrderRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetOrdersByUserUseCase {

    private final OrderRepository orderRepository;
    private final OrderApplicationMapper orderApplicationMapper;

    @Transactional(readOnly = true)
    public List<OrderResult> execute(String userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(orderApplicationMapper::toResult)
                .toList();
    }
}
