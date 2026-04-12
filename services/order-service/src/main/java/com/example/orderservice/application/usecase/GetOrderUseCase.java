package com.example.orderservice.application.usecase;

import com.example.orderservice.application.auth.AuthenticatedUserContext;
import com.example.orderservice.application.exception.ApplicationError;
import com.example.orderservice.application.exception.ApplicationException;
import com.example.orderservice.application.mapper.OrderApplicationMapper;
import com.example.orderservice.domain.model.Order;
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
    public OrderResult execute(String orderId, AuthenticatedUserContext authenticatedUserContext) {
        requireAuthenticated(authenticatedUserContext);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ApplicationException(ApplicationError.ORDER_NOT_FOUND));

        if (!authenticatedUserContext.isAdmin() && !order.getUserId().equals(authenticatedUserContext.userId())) {
            throw new ApplicationException(ApplicationError.FORBIDDEN);
        }

        return orderApplicationMapper.toResult(order);
    }

    private void requireAuthenticated(AuthenticatedUserContext authenticatedUserContext) {
        if (authenticatedUserContext == null
                || authenticatedUserContext.userId() == null
                || authenticatedUserContext.userId().isBlank()) {
            throw new ApplicationException(ApplicationError.UNAUTHORIZED);
        }
    }
}
