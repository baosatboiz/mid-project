package com.example.orderservice.service;

import com.example.orderservice.dto.*;
import com.example.orderservice.entity.*;
import com.example.orderservice.exception.OrderException;
import com.example.orderservice.exception.OrderNotFoundException;
import com.example.orderservice.repository.OrderEventRepository;
import com.example.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventRepository orderEventRepository;

    @Transactional
    public OrderResponse createOrder(OrderCreateRequest request) {
        Order order = new Order();
        order.setUserId(request.userId());
        order.setStatus(OrderStatus.PENDING);

        BigDecimal total = BigDecimal.ZERO;
        if (request.items() == null || request.items().isEmpty()) {
            throw new OrderException("Order must have at least one item");
        }

        for (OrderItemRequest itemReq : request.items()) {
            OrderItem item = new OrderItem();
            item.setProductId(itemReq.productId());
            item.setQuantity(itemReq.quantity());
            item.setPrice(itemReq.price());
            order.addItem(item);
            
            BigDecimal itemTotal = itemReq.price().multiply(BigDecimal.valueOf(itemReq.quantity()));
            total = total.add(itemTotal);
        }
        order.setTotalAmount(total);

        OrderEvent event = new OrderEvent();
        event.setEventType("ORDER_CREATED");
        event.setDescription("Order created by user " + request.userId());
        order.addEvent(event);

        Order savedOrder = orderRepository.save(order);
        
        // TODO: Call Camunda to start process in the next commit phase
        
        return mapToResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(String orderId) {
        return orderRepository.findById(orderId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUser(String userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderEventResponse> getOrderTimeline(String orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new OrderNotFoundException("Order not found: " + orderId);
        }
        return orderEventRepository.findByOrder_OrderIdOrderByCreatedAtAsc(orderId).stream()
                .map(e -> new OrderEventResponse(e.getId(), e.getEventType(), e.getDescription(), e.getCreatedAt()))
                .toList();
    }

    @Transactional
    public OrderResponse cancelOrder(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));

        if (order.getStatus() == OrderStatus.CONFIRMED || 
            order.getStatus() == OrderStatus.CANCELLED_BY_USER || 
            order.getStatus() == OrderStatus.CANCELLED_BY_INVENTORY) {
            throw new OrderException("Cannot cancel order in status: " + order.getStatus());
        }

        order.setStatus(OrderStatus.CANCELLED_BY_USER);

        OrderEvent event = new OrderEvent();
        event.setEventType("USER_CANCELLED");
        event.setDescription("Order cancelled manually via API");
        order.addEvent(event);

        Order savedOrder = orderRepository.save(order);
        
        // TODO: Correlate message to Camunda to cancel if workflow is active
        
        return mapToResponse(savedOrder);
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(i -> new OrderItemResponse(i.getId(), i.getProductId(), i.getQuantity(), i.getPrice()))
                .toList();

        return new OrderResponse(
                order.getOrderId(),
                order.getUserId(),
                order.getStatus(),
                order.getTotalAmount(),
                itemResponses,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
