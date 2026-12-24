package com.secondhand.bag_store.ai.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.order.entity.Order;
import com.secondhand.bag_store.order.entity.OrderItem;
import com.secondhand.bag_store.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class OrderToolService {

    private final OrderRepository orderRepository;
    private final ObjectMapper objectMapper;

    public OrderToolService(
            OrderRepository orderRepository,
            ObjectMapper objectMapper
    ) {
        this.orderRepository = orderRepository;
        this.objectMapper = objectMapper;
    }

    public String getMyOrderStatus(
            Long userId,
            String orderNumber
    ) {

        Order order =
                orderRepository.findByOrderNumber(
                        orderNumber
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "سفارش پیدا نشد"
                        )
                );

        /*
         * VERY IMPORTANT:
         * AI can never inspect another user's order.
         */
        if (order.getUser().getId() != userId) {

            throw new ResourceNotFoundException(
                    "سفارش پیدا نشد"
            );
        }

        List<OrderItemResult> items =
                new ArrayList<>();

        for (OrderItem item :
                order.getItems()) {

            items.add(
                    new OrderItemResult(
                            item.getProductName(),
                            item.getQuantity(),
                            item.getUnitPrice(),
                            item.getTotalPrice()
                    )
            );
        }

        OrderStatusResult result =
                new OrderStatusResult(
                        order.getOrderNumber(),
                        order.getStatus().name(),
                        order.getTotalAmount(),
                        order.getCreatedAt(),
                        items
                );

        try {

            return objectMapper.writeValueAsString(
                    result
            );

        } catch (JsonProcessingException exception) {

            throw new IllegalStateException(
                    "Could not serialize order status",
                    exception
            );
        }
    }

    public record OrderStatusResult(
            String orderNumber,
            String status,
            java.math.BigDecimal totalAmount,
            java.time.LocalDateTime createdAt,
            List<OrderItemResult> items
    ) {
    }

    public record OrderItemResult(
            String productName,
            Integer quantity,
            java.math.BigDecimal unitPrice,
            java.math.BigDecimal totalPrice
    ) {
    }
}