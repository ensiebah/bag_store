package com.secondhand.bag_store.order.controller;

import com.secondhand.bag_store.order.dto.OrderRequest;
import com.secondhand.bag_store.order.dto.OrderResponse;
import com.secondhand.bag_store.order.entity.OrderStatus;
import com.secondhand.bag_store.order.service.OrderService;
import com.secondhand.bag_store.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    public OrderController(
            OrderService orderService,
            UserService userService
    ) {
        this.orderService = orderService;
        this.userService = userService;
    }

    private Long currentUserId(
            Authentication authentication
    ) {
        return userService
                .getUserByEmail(authentication.getName())
                .getId();
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            Authentication authentication,
            @Valid @RequestBody OrderRequest request
    ) {

        Long userId = currentUserId(authentication);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        orderService.createOrder(
                                userId,
                                request
                        )
                );
    }

    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getMyOrders(
            Authentication authentication,
            @PageableDefault(size = 20)
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                orderService.getUserOrders(
                        currentUserId(authentication),
                        pageable
                )
        );
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(
            Authentication authentication,
            @PathVariable Long orderId
    ) {

        return ResponseEntity.ok(
                orderService.getOrder(
                        currentUserId(authentication),
                        orderId
                )
        );
    }

    @PatchMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelMyOrder(
            Authentication authentication,
            @PathVariable Long orderId
    ) {

        return ResponseEntity.ok(
                orderService.cancelOwnOrder(
                        currentUserId(authentication),
                        orderId
                )
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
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