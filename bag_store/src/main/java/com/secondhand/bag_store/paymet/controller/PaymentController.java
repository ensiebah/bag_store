package com.secondhand.bag_store.paymet.controller;

import com.secondhand.bag_store.paymet.dto.PaymentRequest;
import com.secondhand.bag_store.paymet.dto.PaymentResponse;
import com.secondhand.bag_store.paymet.sevice.PaymentService;
import com.secondhand.bag_store.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final UserService userService;

    public PaymentController(
            PaymentService paymentService,
            UserService userService
    ) {
        this.paymentService =
                paymentService;

        this.userService =
                userService;
    }

    private Long currentUserId(
            Authentication authentication
    ) {

        return userService
                .getUserByEmail(
                        authentication.getName()
                )
                .getId();
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
            Authentication authentication,
            @Valid @RequestBody PaymentRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        paymentService.createPayment(
                                currentUserId(authentication),
                                request
                        )
                );
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponse> getPaymentByOrder(
            Authentication authentication,
            @PathVariable Long orderId
    ) {

        return ResponseEntity.ok(
                paymentService.getPaymentByOrder(
                        currentUserId(authentication),
                        orderId
                )
        );
    }

    /*
     * Gateway callback.
     *
     * The real gateway will call this endpoint.
     */
    @GetMapping("/callback")
    public ResponseEntity<PaymentResponse> callback(
            @RequestParam String authority,
            @RequestParam(required = false)
            String status
    ) {

        if ("FAILED".equalsIgnoreCase(status)
                || "CANCELLED".equalsIgnoreCase(status)) {

            return ResponseEntity.ok(
                    paymentService.failPayment(
                            authority
                    )
            );
        }

        return ResponseEntity.ok(
                paymentService.verifyPayment(
                        authority
                )
        );
    }
}