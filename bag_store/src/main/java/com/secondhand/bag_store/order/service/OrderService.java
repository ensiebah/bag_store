package com.secondhand.bag_store.order.service;

import com.secondhand.bag_store.adress.entity.Address;
import com.secondhand.bag_store.adress.repository.AddressRepository;
import com.secondhand.bag_store.cart.entity.Cart;
import com.secondhand.bag_store.cart.entity.CartItem;
import com.secondhand.bag_store.cart.repository.CartRepository;
import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.coupon.entity.Coupon;
import com.secondhand.bag_store.coupon.service.CouponService;
import com.secondhand.bag_store.inventory.service.InventoryService;
import com.secondhand.bag_store.notification.entity.NotificationType;
import com.secondhand.bag_store.notification.service.NotificationService;
import com.secondhand.bag_store.order.dto.OrderItemResponse;
import com.secondhand.bag_store.order.dto.OrderRequest;
import com.secondhand.bag_store.order.dto.OrderResponse;
import com.secondhand.bag_store.order.entity.Order;
import com.secondhand.bag_store.order.entity.OrderItem;
import com.secondhand.bag_store.order.entity.OrderStatus;
import com.secondhand.bag_store.order.repository.OrderRepository;
import com.secondhand.bag_store.product.entity.ProductVariant;
import com.secondhand.bag_store.product.service.ProductPricingService;
import com.secondhand.bag_store.user.entity.User;
import com.secondhand.bag_store.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Transactional
public class OrderService {

    private static final BigDecimal SHIPPING_COST =
            BigDecimal.valueOf(100000);

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final CouponService couponService;
    private final InventoryService inventoryService;
    private final NotificationService notificationService;
    private final ProductPricingService pricingService;

    public OrderService(
            OrderRepository orderRepository,
            UserRepository userRepository,
            CartRepository cartRepository,
            AddressRepository addressRepository,
            CouponService couponService,
            InventoryService inventoryService,
            NotificationService notificationService,
            ProductPricingService pricingService
    ) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.addressRepository = addressRepository;
        this.couponService = couponService;
        this.inventoryService = inventoryService;
        this.notificationService = notificationService;
        this.pricingService = pricingService;
    }

    public OrderResponse createOrder(
            Long userId,
            OrderRequest request
    ) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "کاربر پیدا نشد"
                                )
                        );

        Cart cart =
                cartRepository.findByUserId(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Cart not found"
                                )
                        );

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException(
                    "Cart is empty"
            );
        }

        Address address =
                addressRepository
                        .findByIdAndUserId(
                                request.getAddressId(),
                                userId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "آدرس پیدا نشد"
                                )
                        );

        BigDecimal subtotal =
                BigDecimal.ZERO;

        for (CartItem cartItem :
                cart.getItems()) {

            // TODO(customization-checkout): سبد خرید حالا می‌تواند
            // آیتم سفارشی‌سازی‌شده (بدون variant) هم داشته باشد، ولی
            // فرایند سفارش هنوز از آن پشتیبانی نمی‌کند. تا آن فاز، به‌
            // جای NPE یک خطای واضح می‌دهیم.
            if (cartItem.isCustomized()) {
                throw new BadRequestException(
                        "خرید کیف‌های سفارشی‌سازی‌شده هنوز از طریق سبد خرید پشتیبانی نمی‌شود"
                );
            }

            ProductVariant variant =
                    cartItem.getVariant();

            if (!variant.isActive()
                    || !variant.getProduct().isActive()) {

                throw new BadRequestException(
                        "محصول موجود در سبد خرید شما دیگر موجود نیست"
                );
            }

            if (cartItem.getQuantity() <= 0) {
                throw new BadRequestException(
                        "تعداد سبد خرید نامعتبر است"
                );
            }

            if (variant.getStock()
                    < cartItem.getQuantity()) {

                throw new BadRequestException(
                        "مقدار کافی در انبار وجود ندارد : "
                                + variant.getProduct().getName()
                );
            }

            BigDecimal unitPrice =
                    pricingService.getUnitPrice(
                            variant
                    );

            subtotal =
                    subtotal.add(
                            unitPrice.multiply(
                                    BigDecimal.valueOf(
                                            cartItem.getQuantity()
                                    )
                            )
                    );
        }

        BigDecimal discount =
                BigDecimal.ZERO;

        String couponCode = null;

        if (request.getCouponCode() != null
                && !request.getCouponCode().isBlank()) {

            couponCode =
                    request.getCouponCode()
                            .trim()
                            .toUpperCase();

            Coupon coupon =
                    couponService.validateCoupon(
                            userId,
                            couponCode,
                            subtotal
                    );

            discount =
                    couponService.calculateDiscount(
                            userId,
                            coupon.getCode(),
                            subtotal
                    );
        }

        BigDecimal total =
                subtotal
                        .add(SHIPPING_COST)
                        .subtract(discount);

        if (total.compareTo(BigDecimal.ZERO) < 0) {
            total = BigDecimal.ZERO;
        }

        Order order =
                new Order();

        order.setOrderNumber(
                generateOrderNumber()
        );

        order.setStatus(
                OrderStatus.PENDING_PAYMENT
        );

        order.setSubtotal(
                subtotal
        );

        order.setShippingCost(
                SHIPPING_COST
        );

        order.setDiscountAmount(
                discount
        );

        order.setTotalAmount(
                total
        );

        order.setCouponCode(
                couponCode
        );

        order.setShippingProvince(
                address.getProvince()
        );

        order.setShippingCity(
                address.getCity()
        );

        order.setShippingAddress(
                address.getAddress()
        );

        order.setShippingPostalCode(
                address.getPostalCode()
        );

        order.setShippingBuildingNumber(
                address.getBuildingNumber()
        );

        order.setShippingUnit(
                address.getUnit()
        );

        order.setRecipientPhone(
                user.getPhone()
        );

        order.setUser(user);

        for (CartItem cartItem :
                cart.getItems()) {

            ProductVariant variant =
                    cartItem.getVariant();

            BigDecimal unitPrice =
                    pricingService.getUnitPrice(
                            variant
                    );

            BigDecimal lineTotal =
                    unitPrice.multiply(
                            BigDecimal.valueOf(
                                    cartItem.getQuantity()
                            )
                    );

            OrderItem orderItem =
                    new OrderItem();

            orderItem.setProductName(
                    variant.getProduct().getName()
            );

            orderItem.setSku(
                    variant.getSku()
            );

            orderItem.setQuantity(
                    cartItem.getQuantity()
            );

            orderItem.setUnitPrice(
                    unitPrice
            );

            orderItem.setTotalPrice(
                    lineTotal
            );

            orderItem.setOrder(
                    order
            );

            orderItem.setVariant(
                    variant
            );

            order.getItems().add(
                    orderItem
            );
        }

        Order saved =
                orderRepository.save(order);

        /*
         * FIX: the cart used to stay untouched until PAYMENT succeeded
         * (see PaymentService.verifyPayment), which meant a user could
         * click "place order" more than once on the same cart and get
         * a brand new PENDING_PAYMENT order each time - the items
         * never left the cart, so there was nothing stopping a repeat
         * checkout. The order already has its own frozen snapshot of
         * these items (OrderItem), so the cart's job here is done -
         * clear it now, at order creation, not at payment success.
         */
        cart.getItems().clear();

        cartRepository.save(cart);

        notificationService.create(
                userId,
                "سفارش در انتظار پرداخت",
                "سفارش شما شامل «"
                        + saved.getItemsSummary()
                        + "» ثبت شد و در انتظار پرداخت است. (شماره سفارش: "
                        + saved.getOrderNumber()
                        + ")",
                NotificationType.ORDER_CREATED
        );

        return mapToResponse(saved);
    }

    /*
     * Self-service cancel: lets a customer cancel their OWN order
     * while it's still just PENDING_PAYMENT (before any money has
     * actually moved). Reuses updateStatus() for the actual
     * transition/notification logic, but adds the ownership check
     * that method doesn't have (it's normally called by an admin, who
     * is allowed to touch any order).
     */
    public OrderResponse cancelOwnOrder(
            Long userId,
            Long orderId
    ) {

        Order order =
                orderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "سفارش پیدا نشد"
                                )
                        );

        if (order.getUser().getId() != userId) {

            throw new BadRequestException(
                    "You cannot cancel this order"
            );
        }

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {

            throw new BadRequestException(
                    "Only an order that is still waiting for payment can be cancelled here"
            );
        }

        return updateStatus(orderId, OrderStatus.CANCELLED);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(
            Long userId,
            Long orderId
    ) {

        Order order =
                orderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "سفارش پیدا نشد"
                                )
                        );

        if (order.getUser().getId()
                != userId) {

            throw new BadRequestException(
                    "You cannot view this order"
            );
        }

        return mapToResponse(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getUserOrders(
            Long userId,
            Pageable pageable
    ) {

        return orderRepository
                .findByUserId(
                        userId,
                        pageable
                )
                .map(this::mapToResponse);
    }

    /**
     * FIX: the old version built {@code oldStatus} as {@code null} and
     * ran the transition check BEFORE ever loading the order, so
     * {@code isValidStatusTransition(null, newStatus)} always hit the
     * switch on a null enum and threw a NullPointerException - this
     * method could never succeed. Now we load the order first, read
     * its real current status, validate THAT, and only then apply
     * the change.
     */
    public OrderResponse updateStatus(
            Long orderId,
            OrderStatus newStatus
    ) {

        if (newStatus == null) {
            throw new BadRequestException(
                    "وضعیت جدید سفارش الزامی است"
            );
        }

        Order order =
                orderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "سفارش پیدا نشد"
                                )
                        );

        OrderStatus oldStatus =
                order.getStatus();

        if (oldStatus == newStatus) {
            return mapToResponse(order);
        }

        if (!isValidStatusTransition(
                oldStatus,
                newStatus
        )) {

            throw new BadRequestException(
                    "Invalid order status transition: "
                            + oldStatus
                            + " -> "
                            + newStatus
            );
        }

        boolean stockAlreadyConsumed =
                oldStatus == OrderStatus.PAID
                        || oldStatus == OrderStatus.PROCESSING
                        || oldStatus == OrderStatus.SHIPPED
                        || oldStatus == OrderStatus.DELIVERED;

        boolean restoringStock =
                newStatus == OrderStatus.CANCELLED
                        || newStatus == OrderStatus.REFUNDED;

        if (restoringStock
                && stockAlreadyConsumed) {

            for (OrderItem item :
                    order.getItems()) {

                if (item.getVariant() != null) {

                    inventoryService.increaseStock(
                            item.getVariant().getId(),
                            item.getQuantity(),
                            com.secondhand.bag_store.inventory.entity.InventoryMovementType.RETURN,
                            "Order " + order.getOrderNumber()
                                    + " status changed to "
                                    + newStatus
                    );
                }
            }
        }

        order.setStatus(newStatus);

        Order saved =
                orderRepository.save(order);

        NotificationType notificationType = null;
        String title = null;
        String message = null;

        if (newStatus == OrderStatus.SHIPPED) {

            notificationType =
                    NotificationType.ORDER_SHIPPED;

            title = "سفارش ارسال شده";

            message =
                    "سفارش شما شامل «"
                            + order.getItemsSummary()
                            + "» ارسال شد. (شماره سفارش: "
                            + order.getOrderNumber()
                            + ")";

        } else if (newStatus == OrderStatus.DELIVERED) {

            notificationType =
                    NotificationType.ORDER_DELIVERED;

            title = "سفارش تحویل داده شده";

            message =
                    "سفارش شما شامل «"
                            + order.getItemsSummary()
                            + "» تحویل داده شد. (شماره سفارش: "
                            + order.getOrderNumber()
                            + ")";

        } else if (newStatus == OrderStatus.CANCELLED) {

            notificationType =
                    NotificationType.GENERAL;

            title = "سفارش لغو شد";

            message =
                    "سفارش شما شامل «"
                            + order.getItemsSummary()
                            + "» لغو شد. (شماره سفارش: "
                            + order.getOrderNumber()
                            + ")";
        }

        if (notificationType != null) {

            notificationService.create(
                    order.getUser().getId(),
                    title,
                    message,
                    notificationType
            );
        }

        return mapToResponse(saved);
    }

    private String generateOrderNumber() {

        String orderNumber;

        do {

            orderNumber =
                    "ORD-"
                            + UUID.randomUUID()
                            .toString()
                            .substring(0, 8)
                            .toUpperCase();

        } while (
                orderRepository.existsByOrderNumber(
                        orderNumber
                )
        );

        return orderNumber;
    }

    private OrderResponse mapToResponse(
            Order order
    ) {

        OrderResponse response =
                new OrderResponse();

        response.setId(
                order.getId()
        );

        response.setOrderNumber(
                order.getOrderNumber()
        );

        response.setStatus(
                order.getStatus()
        );

        response.setSubtotal(
                order.getSubtotal()
        );

        response.setShippingCost(
                order.getShippingCost()
        );

        response.setDiscountAmount(
                order.getDiscountAmount()
        );

        response.setTotalAmount(
                order.getTotalAmount()
        );

        response.setShippingProvince(
                order.getShippingProvince()
        );

        response.setShippingCity(
                order.getShippingCity()
        );

        response.setShippingAddress(
                order.getShippingAddress()
        );

        response.setShippingPostalCode(
                order.getShippingPostalCode()
        );

        response.setShippingBuildingNumber(
                order.getShippingBuildingNumber()
        );

        response.setShippingUnit(
                order.getShippingUnit()
        );

        response.setRecipientPhone(
                order.getRecipientPhone()
        );

        response.setItems(
                order.getItems()
                        .stream()
                        .map(this::mapItemToResponse)
                        .toList()
        );

        response.setCreatedAt(
                order.getCreatedAt()
        );

        return response;
    }

    private OrderItemResponse mapItemToResponse(
            OrderItem item
    ) {

        OrderItemResponse response =
                new OrderItemResponse();

        response.setId(
                item.getId()
        );

        response.setProductName(
                item.getProductName()
        );

        response.setSku(
                item.getSku()
        );

        if (item.getVariant() != null) {

            response.setColor(
                    item.getVariant().getColor()
            );

            response.setSize(
                    item.getVariant().getSize()
            );
        }

        response.setQuantity(
                item.getQuantity()
        );

        response.setUnitPrice(
                item.getUnitPrice()
        );

        response.setTotalPrice(
                item.getTotalPrice()
        );

        return response;
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(
            Pageable pageable
    ) {

        return orderRepository
                .findAll(pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrdersByStatus(
            OrderStatus status,
            Pageable pageable
    ) {

        if (status == null) {

            throw new BadRequestException(
                    "وضعیت سفارش الزامی است"
            );
        }

        return orderRepository
                .findByStatus(
                        status,
                        pageable
                )
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> searchOrders(
            String orderNumber,
            Pageable pageable
    ) {

        if (orderNumber == null
                || orderNumber.isBlank()) {

            return getAllOrders(pageable);
        }

        return orderRepository
                .findByOrderNumberContainingIgnoreCase(
                        orderNumber.trim(),
                        pageable
                )
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderForAdmin(
            Long orderId
    ) {

        Order order =
                orderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "سفارش پیدا نشد"
                                )
                        );

        return mapToResponse(order);
    }

    private boolean isValidStatusTransition(
            OrderStatus current,
            OrderStatus next
    ) {

        if (next == null) {
            return false;
        }

        if (current == next) {
            return true;
        }

        return switch (current) {

            case PENDING_PAYMENT ->
                    next == OrderStatus.PAID
                            || next == OrderStatus.CANCELLED;

            case PAID ->
                    next == OrderStatus.PROCESSING
                            || next == OrderStatus.CANCELLED
                            || next == OrderStatus.REFUNDED;

            case PROCESSING ->
                    next == OrderStatus.SHIPPED
                            || next == OrderStatus.CANCELLED
                            || next == OrderStatus.REFUNDED;

            case SHIPPED ->
                    next == OrderStatus.DELIVERED
                            || next == OrderStatus.REFUNDED;

            case DELIVERED ->
                    next == OrderStatus.REFUNDED;

            case CANCELLED,
                 REFUNDED ->
                    false;
        };
    }
}