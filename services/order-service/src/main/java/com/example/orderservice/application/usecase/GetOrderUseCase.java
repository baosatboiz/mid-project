package com.example.orderservice.application.usecase;

import com.example.orderservice.application.exception.ApplicationError;
import com.example.orderservice.application.exception.ApplicationException;
import com.example.orderservice.application.mapper.OrderApplicationMapper;
import com.example.orderservice.application.result.OrderResult;
import com.example.orderservice.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetOrderUseCase {

    private final OrderRepository orderRepository;
    private final OrderApplicationMapper orderApplicationMapper;

    @Transactional(readOnly = true)
    public OrderResult execute(String orderId) {
        return orderRepository.findById(orderId)
                .map(orderApplicationMapper::toResult)
                .orElseThrow(() -> new ApplicationException(ApplicationError.ORDER_NOT_FOUND));
    }
}
