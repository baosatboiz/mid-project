package com.example.orderservice.application.usecase;

import com.example.orderservice.application.command.CreateOrderCommand;
import com.example.orderservice.application.exception.ApplicationError;
import com.example.orderservice.application.exception.ApplicationException;
import com.example.orderservice.application.mapper.OrderApplicationMapper;
import com.example.orderservice.application.port.CheckoutItemPayload;
import com.example.orderservice.application.port.CheckoutOrchestrator;
import com.example.orderservice.application.port.CheckoutStartPayload;
import com.example.orderservice.application.result.OrderResult;
import com.example.orderservice.domain.model.Order;
import com.example.orderservice.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateOrderUseCase {

    private final OrderRepository orderRepository;
    private final CheckoutOrchestrator checkoutOrchestrator;
    private final OrderApplicationMapper orderApplicationMapper;

    @Transactional
    public OrderResult execute(String authenticatedUserId, CreateOrderCommand command) {
        if (authenticatedUserId == null || authenticatedUserId.isBlank()) {
            throw new ApplicationException(ApplicationError.UNAUTHORIZED);
        }

        if (command.items() == null || command.items().isEmpty()) {
            throw new ApplicationException(ApplicationError.MISSING_REQUIRED_FIELD);
        }

        Order order = Order.create(authenticatedUserId);
        command.items().forEach(item -> order.addItem(item.productId(), item.quantity(), item.price()));

        Order persistedOrder = orderRepository.save(order);

        try {
            checkoutOrchestrator.startCheckout(new CheckoutStartPayload(
                    persistedOrder.getOrderId(),
                    persistedOrder.getUserId(),
                    persistedOrder.getTotalAmount(),
                    persistedOrder.getItems().stream()
                            .map(item -> new CheckoutItemPayload(item.productId(), item.quantity(), item.price()))
                            .toList()
            ));
        } catch (RuntimeException exception) {
            throw new ApplicationException(ApplicationError.SAGA_START_FAILED, exception);
        }

        persistedOrder.markCheckoutSagaStarted();
        Order updatedOrder = orderRepository.save(persistedOrder);
        return orderApplicationMapper.toResult(updatedOrder);
    }
}
