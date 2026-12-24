package com.secondhand.bag_store.paymet.sevice;

import com.secondhand.bag_store.cart.repository.CartRepository;
import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.coupon.service.CouponService;
import com.secondhand.bag_store.inventory.service.InventoryService;
import com.secondhand.bag_store.notification.entity.NotificationType;
import com.secondhand.bag_store.notification.service.NotificationService;
import com.secondhand.bag_store.order.entity.Order;
import com.secondhand.bag_store.order.entity.OrderItem;
import com.secondhand.bag_store.order.entity.OrderStatus;
import com.secondhand.bag_store.order.repository.OrderRepository;
import com.secondhand.bag_store.paymet.dto.PaymentRequest;
import com.secondhand.bag_store.paymet.dto.PaymentResponse;
import com.secondhand.bag_store.paymet.entity.Payment;
import com.secondhand.bag_store.paymet.entity.PaymentStatus;
import com.secondhand.bag_store.paymet.gateway.PaymentGateway;
import com.secondhand.bag_store.paymet.gateway.PaymentGatewayResponse;
import com.secondhand.bag_store.paymet.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final InventoryService inventoryService;
    private final CartRepository cartRepository;
    private final CouponService couponService;
    private final NotificationService notificationService;
    private final PaymentGateway paymentGateway;

    @Value("${app.payment.callback-url:http://localhost:3000/payment/callback}")
    private String callbackUrl;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            InventoryService inventoryService,
            CartRepository cartRepository,
            CouponService couponService,
            NotificationService notificationService,
            PaymentGateway paymentGateway
    ) {

        this.paymentRepository =
                paymentRepository;

        this.orderRepository =
                orderRepository;

        this.inventoryService =
                inventoryService;

        this.cartRepository =
                cartRepository;

        this.couponService =
                couponService;

        this.notificationService =
                notificationService;

        this.paymentGateway =
                paymentGateway;
    }

    public PaymentResponse createPayment(
            Long userId,
            PaymentRequest request
    ) {

        if (request.getOrderId() == null) {

            throw new BadRequestException(
                    "Order ID is required"
            );
        }

        if (request.getGateway() == null
                || request.getGateway().isBlank()) {

            throw new BadRequestException(
                    "Payment gateway is required"
            );
        }

        Order order =
                orderRepository.findById(
                        request.getOrderId()
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "سفارش پیدا نشد"
                        )
                );

        if (order.getUser().getId()
                != userId) {

            throw new BadRequestException(
                    "You cannot pay for this order"
            );
        }

        if (order.getStatus()
                != OrderStatus.PENDING_PAYMENT) {

            throw new BadRequestException(
                    "Order is not waiting for payment"
            );
        }

        Payment existingPayment =
                paymentRepository
                        .findByOrderId(
                                order.getId()
                        )
                        .orElse(null);

        if (existingPayment != null
                && existingPayment.getStatus()
                == PaymentStatus.SUCCESS) {

            throw new BadRequestException(
                    "سفارش از قبل پرداخت شده است"
            );
        }

        Payment payment =
                existingPayment;

        if (payment == null) {

            payment =
                    new Payment();

            payment.setOrder(order);

        } else if (
                payment.getStatus()
                        != PaymentStatus.PENDING
                        && payment.getStatus()
                        != PaymentStatus.FAILED
        ) {

            throw new BadRequestException(
                    "Payment cannot be restarted"
            );
        }

        payment.setAmount(
                order.getTotalAmount()
        );

        payment.setGateway(
                request.getGateway()
                        .trim()
        );

        payment.setStatus(
                PaymentStatus.PENDING
        );

        PaymentGatewayResponse gatewayResponse =
                paymentGateway.createPayment(
                        order.getTotalAmount(),
                        order.getOrderNumber(),
                        callbackUrl
                );

        if (!gatewayResponse.isSuccessful()) {

            payment.setStatus(
                    PaymentStatus.FAILED
            );

            paymentRepository.save(payment);

            throw new BadRequestException(
                    gatewayResponse.getMessage()
            );
        }

        payment.setAuthority(
                gatewayResponse.getAuthority()
        );

        Payment saved =
                paymentRepository.save(payment);

        return mapToResponse(
                saved,
                gatewayResponse.getPaymentUrl()
        );
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByOrder(
            Long userId,
            Long orderId
    ) {

        Payment payment =
                paymentRepository
                        .findByOrderId(orderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Payment not found"
                                )
                        );

        if (payment.getOrder()
                .getUser()
                .getId()
                != userId) {

            throw new BadRequestException(
                    "You cannot view this payment"
            );
        }

        return mapToResponse(payment);
    }

    public PaymentResponse verifyPayment(
            String authority
    ) {

        if (authority == null
                || authority.isBlank()) {

            throw new BadRequestException(
                    "Payment authority is required"
            );
        }

        Payment payment =
                paymentRepository
                        .findByAuthority(
                                authority
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Payment not found"
                                )
                        );

        if (payment.getStatus()
                == PaymentStatus.SUCCESS) {

            return mapToResponse(payment);
        }

        if (payment.getStatus()
                != PaymentStatus.PENDING) {

            throw new BadRequestException(
                    "Payment is not pending"
            );
        }

        Order order =
                payment.getOrder();

        if (order.getStatus()
                != OrderStatus.PENDING_PAYMENT) {

            throw new BadRequestException(
                    "Order is not waiting for payment"
            );
        }

        PaymentGatewayResponse result =
                paymentGateway.verifyPayment(
                        payment.getAmount(),
                        authority
                );

        if (!result.isSuccessful()) {

            payment.setStatus(
                    PaymentStatus.FAILED
            );

            paymentRepository.save(payment);

            throw new BadRequestException(
                    result.getMessage()
            );
        }

        /*
         * IMPORTANT:
         * Stock is changed only after
         * successful payment verification.
         */
        for (OrderItem item :
                order.getItems()) {

            if (item.getVariant() == null) {

                throw new BadRequestException(
                        "Order contains invalid product variant"
                );
            }

            inventoryService.decreaseStock(
                    item.getVariant().getId(),
                    item.getQuantity(),
                    "Paid order "
                            + order.getOrderNumber()
            );
        }

        payment.setStatus(
                PaymentStatus.SUCCESS
        );

        payment.setAuthority(
                authority
        );

        payment.setTransactionId(
                result.getTransactionId()
        );

        order.setStatus(
                OrderStatus.PAID
        );

        orderRepository.save(order);

        Payment saved =
                paymentRepository.save(payment);

        /*
         * Coupon gets consumed only after
         * successful payment.
         */
        couponService.recordUsage(
                order.getUser().getId(),
                order.getId()
        );

        /*
         * FIX: cart-clearing moved to OrderService.createOrder() - by
         * the time payment succeeds, the cart for these items was
         * already emptied back when the order was placed, so there's
         * nothing left to do here. (Left CartRepository as a
         * constructor dependency in case a future feature needs it
         * again here.)
         */

        notificationService.create(
                order.getUser().getId(),
                "پرداخت موفق",
                "پرداخت سفارش شامل «"
                        + order.getItemsSummary()
                        + "» با موفقیت انجام شد. (شماره سفارش: "
                        + order.getOrderNumber()
                        + ")",
                NotificationType.PAYMENT_SUCCESS
        );

        return mapToResponse(saved);
    }

    public PaymentResponse failPayment(
            String authority
    ) {

        Payment payment =
                paymentRepository
                        .findByAuthority(
                                authority
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Payment not found"
                                )
                        );

        if (payment.getStatus()
                == PaymentStatus.SUCCESS) {

            throw new BadRequestException(
                    "Successful payment cannot be failed"
            );
        }

        payment.setStatus(
                PaymentStatus.FAILED
        );

        return mapToResponse(
                paymentRepository.save(payment)
        );
    }

    public PaymentResponse refundPayment(
            Long userId,
            Long paymentId
    ) {

        Payment payment =
                paymentRepository.findById(
                        paymentId
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payment not found"
                        )
                );

        if (payment.getOrder()
                .getUser()
                .getId()
                != userId) {

            throw new BadRequestException(
                    "You cannot refund this payment"
            );
        }

        if (payment.getStatus()
                != PaymentStatus.SUCCESS) {

            throw new BadRequestException(
                    "Only successful payments can be refunded"
            );
        }

        PaymentGatewayResponse result =
                paymentGateway.refundPayment(
                        payment.getAmount(),
                        payment.getAuthority()
                );

        if (!result.isSuccessful()) {

            throw new BadRequestException(
                    result.getMessage()
            );
        }

        payment.setStatus(
                PaymentStatus.REFUNDED
        );

        payment.setTransactionId(
                result.getTransactionId()
        );

        /*
         * Restore stock after successful refund.
         */
        Order order =
                payment.getOrder();

        for (OrderItem item :
                order.getItems()) {

            inventoryService.increaseStock(
                    item.getVariant().getId(),
                    item.getQuantity(),
                    com.secondhand.bag_store.inventory.entity.InventoryMovementType.RETURN,
                    "Refunded order "
                            + order.getOrderNumber()
            );
        }

        order.setStatus(
                OrderStatus.REFUNDED
        );

        orderRepository.save(order);

        return mapToResponse(
                paymentRepository.save(payment)
        );
    }

    private PaymentResponse mapToResponse(
            Payment payment
    ) {

        return mapToResponse(
                payment,
                null
        );
    }

    private PaymentResponse mapToResponse(
            Payment payment,
            String paymentUrl
    ) {

        PaymentResponse response =
                new PaymentResponse();

        response.setId(
                payment.getId()
        );

        response.setAmount(
                payment.getAmount()
        );

        response.setStatus(
                payment.getStatus()
        );

        response.setGateway(
                payment.getGateway()
        );

        response.setAuthority(
                payment.getAuthority()
        );

        response.setTransactionId(
                payment.getTransactionId()
        );

        response.setOrderId(
                payment.getOrder().getId()
        );

        response.setPaymentUrl(
                paymentUrl
        );

        response.setCreatedAt(
                payment.getCreatedAt()
        );

        return response;
    }
}