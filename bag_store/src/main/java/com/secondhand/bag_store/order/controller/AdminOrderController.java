package com.secondhand.bag_store.order.controller;

import com.secondhand.bag_store.order.dto.OrderResponse;
import com.secondhand.bag_store.order.entity.OrderStatus;
import com.secondhand.bag_store.order.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/orders")
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(
            OrderService orderService
    ) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getAllOrders(

            @RequestParam(required = false)
            OrderStatus status,

            @RequestParam(required = false)
            String orderNumber,

            @PageableDefault(
                    size = 20,
                    sort = "createdAt"
            )
            Pageable pageable
    ) {

        if (orderNumber != null
                && !orderNumber.isBlank()) {

            return ResponseEntity.ok(
                    orderService.searchOrders(
                            orderNumber,
                            pageable
                    )
            );
        }

        if (status != null) {

            return ResponseEntity.ok(
                    orderService.getOrdersByStatus(
                            status,
                            pageable
                    )
            );
        }

        return ResponseEntity.ok(
                orderService.getAllOrders(
                        pageable
                )
        );
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(
            @PathVariable Long orderId
    ) {

        return ResponseEntity.ok(
                orderService.getOrderForAdmin(
                        orderId
                )
        );
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderResponse> updateStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status
    ) {

        return ResponseEntity.ok(
                orderService.updateStatus(
                        orderId,
                        status
                )
        );
    }
}