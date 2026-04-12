package com.example.orderservice.application.usecase;

import com.example.orderservice.application.auth.AuthenticatedUserContext;
import com.example.orderservice.application.exception.ApplicationError;
import com.example.orderservice.application.exception.ApplicationException;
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
    public List<OrderResult> executeForUser(String userId, AuthenticatedUserContext authenticatedUserContext) {
        requireAuthenticated(authenticatedUserContext);

        if (!authenticatedUserContext.isAdmin()) {
            throw new ApplicationException(ApplicationError.FORBIDDEN);
        }

        return fetchOrdersByUserId(userId);
    }

    private List<OrderResult> fetchOrdersByUserId(String userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(orderApplicationMapper::toResult)
                .toList();
    }

    private void requireAuthenticated(AuthenticatedUserContext authenticatedUserContext) {
        if (authenticatedUserContext == null
                || authenticatedUserContext.userId() == null
                || authenticatedUserContext.userId().isBlank()) {
            throw new ApplicationException(ApplicationError.UNAUTHORIZED);
        }
    }
}
