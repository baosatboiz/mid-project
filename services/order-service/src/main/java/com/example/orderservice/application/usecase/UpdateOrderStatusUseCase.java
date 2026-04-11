package com.example.orderservice.application.usecase;

import com.example.orderservice.application.command.UpdateOrderStatusCommand;
import com.example.orderservice.application.exception.ApplicationError;
import com.example.orderservice.application.exception.ApplicationException;
import com.example.orderservice.application.mapper.OrderApplicationMapper;
import com.example.orderservice.application.result.OrderResult;
import com.example.orderservice.domain.exception.InvalidOrderStateException;
import com.example.orderservice.domain.model.Order;
import com.example.orderservice.domain.model.OrderStatus;
import com.example.orderservice.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateOrderStatusUseCase {

    private final OrderRepository orderRepository;
    private final OrderApplicationMapper orderApplicationMapper;

    @Transactional
    public OrderResult execute(String orderId, UpdateOrderStatusCommand command) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ApplicationException(ApplicationError.ORDER_NOT_FOUND));

        try {
            if (command.status() == OrderStatus.WAITING_PAYMENT) {
                order.markWaitingPayment(command.reason());
            } else if (command.status() == OrderStatus.CONFIRMED) {
                order.confirm(command.reason());
            } else if (command.status() == OrderStatus.CANCELLED) {
                order.cancel(command.reason());
            } else {
                throw new ApplicationException(ApplicationError.INVALID_ORDER_STATE);
            }
        } catch (InvalidOrderStateException exception) {
            throw new ApplicationException(ApplicationError.INVALID_ORDER_STATE, exception);
        }

        return orderApplicationMapper.toResult(orderRepository.save(order));
    }
}
