package com.secondhand.bag_store.user.service;

import com.secondhand.bag_store.order.entity.OrderStatus;
import com.secondhand.bag_store.order.repository.OrderItemRepository;
import com.secondhand.bag_store.order.repository.OrderRepository;
import com.secondhand.bag_store.product.repository.ProductRepository;
import com.secondhand.bag_store.user.dto.DashboardStatsResponse;
import com.secondhand.bag_store.user.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private static final int TOP_PRODUCTS_LIMIT = 5;

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public DashboardService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            UserRepository userRepository,
            ProductRepository productRepository
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    public DashboardStatsResponse getStats() {

        // LinkedHashMap (not HashMap) so the statuses come back in the
        // same order every time, matching OrderStatus's declared order
        // (PENDING_PAYMENT -> ... -> REFUNDED) instead of jumping
        // around randomly on the frontend.
        Map<String, Long> ordersByStatus = new LinkedHashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            ordersByStatus.put(
                    status.name(),
                    orderRepository.countByStatus(status)
            );
        }

        List<Object[]> topProductRows =
                orderItemRepository.findTopSellingProducts(
                        List.of(
                                OrderStatus.PENDING_PAYMENT,
                                OrderStatus.CANCELLED,
                                OrderStatus.REFUNDED
                        ),
                        PageRequest.of(0, TOP_PRODUCTS_LIMIT)
                );

        List<DashboardStatsResponse.TopProduct> topProducts =
                topProductRows.stream()
                        .map(row -> new DashboardStatsResponse.TopProduct(
                                (String) row[0],
                                ((Number) row[1]).longValue()
                        ))
                        .toList();

        return new DashboardStatsResponse(
                orderRepository.sumRevenue(
                        List.of(
                                OrderStatus.PENDING_PAYMENT,
                                OrderStatus.CANCELLED
                        )
                ),
                orderRepository.count(),
                userRepository.count(),
                productRepository.count(),
                ordersByStatus,
                topProducts
        );
    }
}
