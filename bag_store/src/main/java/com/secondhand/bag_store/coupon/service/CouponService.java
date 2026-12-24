package com.secondhand.bag_store.coupon.service;

import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.coupon.dto.CouponRequest;
import com.secondhand.bag_store.coupon.dto.CouponResponse;
import com.secondhand.bag_store.coupon.entity.Coupon;
import com.secondhand.bag_store.coupon.entity.CouponUsage;
import com.secondhand.bag_store.coupon.entity.DiscountType;
import com.secondhand.bag_store.coupon.repository.CouponRepository;
import com.secondhand.bag_store.coupon.repository.CouponUsageRepository;
import com.secondhand.bag_store.order.entity.Order;
import com.secondhand.bag_store.order.repository.OrderRepository;
import com.secondhand.bag_store.user.entity.User;
import com.secondhand.bag_store.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
@Transactional
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public CouponService(
            CouponRepository couponRepository,
            CouponUsageRepository couponUsageRepository,
            UserRepository userRepository,
            OrderRepository orderRepository
    ) {
        this.couponRepository = couponRepository;
        this.couponUsageRepository = couponUsageRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public CouponResponse getByCode(String code) {

        Coupon coupon =
                findCoupon(code);

        return mapToResponse(coupon);
    }

    public BigDecimal calculateDiscount(
            Long userId,
            String code,
            BigDecimal orderAmount
    ) {

        Coupon coupon =
                validateCoupon(
                        userId,
                        code,
                        orderAmount
                );

        BigDecimal discount;

        if (coupon.getDiscountType()
                == DiscountType.PERCENTAGE) {

            discount =
                    orderAmount
                            .multiply(
                                    coupon.getDiscountValue()
                            )
                            .divide(
                                    BigDecimal.valueOf(100),
                                    2,
                                    RoundingMode.HALF_UP
                            );

        } else {

            discount =
                    coupon.getDiscountValue();
        }

        if (coupon.getMaximumDiscountAmount()
                != null
                && discount.compareTo(
                coupon.getMaximumDiscountAmount()
        ) > 0) {

            discount =
                    coupon.getMaximumDiscountAmount();
        }

        if (discount.compareTo(orderAmount) > 0) {
            discount = orderAmount;
        }

        return discount.max(BigDecimal.ZERO);
    }

    public Coupon validateCoupon(
            Long userId,
            String code,
            BigDecimal orderAmount
    ) {

        if (userId == null) {
            throw new BadRequestException(
                    "User is required"
            );
        }

        if (code == null || code.isBlank()) {
            throw new BadRequestException(
                    "کد تخفیف الزامی است"
            );
        }

        if (orderAmount == null
                || orderAmount.compareTo(BigDecimal.ZERO) < 0) {

            throw new BadRequestException(
                    "مبلغ سفارش نامعتبر است"
            );
        }

        Coupon coupon =
                findCoupon(code);

        LocalDateTime now =
                LocalDateTime.now();

        if (!coupon.isActive()) {
            throw new BadRequestException(
                    "Coupon is inactive"
            );
        }

        if (coupon.getStartsAt() != null
                && now.isBefore(coupon.getStartsAt())) {

            throw new BadRequestException(
                    "Coupon is not active yet"
            );
        }

        if (coupon.getExpiresAt() != null
                && now.isAfter(coupon.getExpiresAt())) {

            throw new BadRequestException(
                    "Coupon has expired"
            );
        }

        if (coupon.getUsageLimit() != null
                && coupon.getUsedCount()
                >= coupon.getUsageLimit()) {

            throw new BadRequestException(
                    "Coupon usage limit reached"
            );
        }

        if (coupon.getMinimumOrderAmount() != null
                && orderAmount.compareTo(
                coupon.getMinimumOrderAmount()
        ) < 0) {

            throw new BadRequestException(
                    "مبلغ سفارش کمتر از حداقل مورد نیاز است"
            );
        }

        long userUsage =
                couponUsageRepository
                        .countByCouponIdAndUserId(
                                coupon.getId(),
                                userId
                        );

        if (coupon.getPerUserLimit() != null
                && userUsage
                >= coupon.getPerUserLimit()) {

            throw new BadRequestException(
                    "شما قبلاً حداکثر دفعات مجاز از این کد تخفیف استفاده کرده‌اید"
            );
        }

        return coupon;
    }

    public void recordUsage(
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
                    "You cannot use this order"
            );
        }

        if (order.getCouponCode() == null
                || order.getCouponCode().isBlank()) {

            return;
        }

        if (couponUsageRepository
                .existsByOrderId(orderId)) {

            return;
        }

        Coupon coupon =
                findCoupon(order.getCouponCode()
                );

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "کاربر پیدا نشد"
                                )
                        );

        long currentUserUsage =
                couponUsageRepository
                        .countByCouponIdAndUserId(
                                coupon.getId(),
                                userId
                        );

        if (coupon.getPerUserLimit() != null
                && currentUserUsage
                >= coupon.getPerUserLimit()) {

            throw new BadRequestException(
                    "Coupon per-user limit reached"
            );
        }

        if (coupon.getUsageLimit() != null
                && coupon.getUsedCount()
                >= coupon.getUsageLimit()) {

            throw new BadRequestException(
                    "Coupon usage limit reached"
            );
        }

        CouponUsage usage =
                new CouponUsage();

        usage.setCoupon(coupon);
        usage.setUser(user);
        usage.setOrder(order);

        couponUsageRepository.save(usage);

        coupon.setUsedCount(
                coupon.getUsedCount() + 1
        );

        couponRepository.save(coupon);
    }

    private Coupon findCoupon(String code) {

        String normalized =
                code.trim()
                        .toUpperCase(Locale.ROOT);

        return couponRepository
                .findByCodeAndActiveTrue(normalized)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "کد تخفیف پیدا نشد یا غیرفعال است"
                        )
                );
    }

    private CouponResponse mapToResponse(
            Coupon coupon
    ) {

        CouponResponse response =
                new CouponResponse();

        response.setId(
                coupon.getId()
        );

        response.setCode(
                coupon.getCode()
        );

        response.setDiscountType(
                coupon.getDiscountType()
        );

        response.setDiscountValue(
                coupon.getDiscountValue()
        );

        response.setMinimumOrderAmount(
                coupon.getMinimumOrderAmount()
        );

        response.setMaximumDiscountAmount(
                coupon.getMaximumDiscountAmount()
        );

        response.setStartsAt(
                coupon.getStartsAt()
        );

        response.setExpiresAt(
                coupon.getExpiresAt()
        );

        response.setUsageLimit(
                coupon.getUsageLimit()
        );

        response.setUsedCount(
                coupon.getUsedCount()
        );

        response.setPerUserLimit(
                coupon.getPerUserLimit()
        );

        response.setActive(
                coupon.isActive()
        );

        return response;
    }

    /*
     * FIX: was declared as
     *   getAll(DataWebProperties.Pageable pageable)
     * and cast to (Pageable) inside the method. DataWebProperties.Pageable
     * is a Spring Boot *configuration-properties* class, completely
     * unrelated to org.springframework.data.domain.Pageable - the cast
     * doesn't compile. The method just needs the real Pageable type,
     * used directly, like every other paged query in this project.
     */
    @Transactional(readOnly = true)
    public Page<CouponResponse> getAll(
            Pageable pageable
    ) {

        return couponRepository
                .findAll(pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public CouponResponse getById(
            Long id
    ) {

        Coupon coupon =
                couponRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "کد تخفیف پیدا نشد"
                                )
                        );

        return mapToResponse(coupon);
    }

    public CouponResponse create(
            CouponRequest request
    ) {

        String code =
                request.getCode()
                        .trim()
                        .toUpperCase();

        if (couponRepository.existsByCode(code)) {

            throw new BadRequestException(
                    "این کد تخفیف قبلاً وجود دارد"
            );
        }

        validateCouponRequest(request);

        Coupon coupon =
                new Coupon();

        coupon.setCode(code);
        coupon.setDiscountType(
                request.getDiscountType()
        );
        coupon.setDiscountValue(
                request.getDiscountValue()
        );
        coupon.setMinimumOrderAmount(
                request.getMinimumOrderAmount()
        );
        coupon.setMaximumDiscountAmount(
                request.getMaximumDiscountAmount()
        );
        coupon.setStartsAt(
                request.getStartsAt()
        );
        coupon.setExpiresAt(
                request.getExpiresAt()
        );
        coupon.setUsageLimit(
                request.getUsageLimit()
        );
        coupon.setUsedCount(0);
        coupon.setPerUserLimit(
                request.getPerUserLimit()
        );
        coupon.setActive(
                request.isActive()
        );

        return mapToResponse(
                couponRepository.save(coupon)
        );
    }

    public CouponResponse update(
            Long id,
            CouponRequest request
    ) {

        Coupon coupon =
                couponRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "کد تخفیف پیدا نشد"
                                )
                        );

        String code =
                request.getCode()
                        .trim()
                        .toUpperCase();

        if (!coupon.getCode().equals(code)
                && couponRepository.existsByCode(code)) {

            throw new BadRequestException(
                    "این کد تخفیف قبلاً وجود دارد"
            );
        }

        validateCouponRequest(request);

        coupon.setCode(code);
        coupon.setDiscountType(
                request.getDiscountType()
        );
        coupon.setDiscountValue(
                request.getDiscountValue()
        );
        coupon.setMinimumOrderAmount(
                request.getMinimumOrderAmount()
        );
        coupon.setMaximumDiscountAmount(
                request.getMaximumDiscountAmount()
        );
        coupon.setStartsAt(
                request.getStartsAt()
        );
        coupon.setExpiresAt(
                request.getExpiresAt()
        );
        coupon.setUsageLimit(
                request.getUsageLimit()
        );
        coupon.setPerUserLimit(
                request.getPerUserLimit()
        );
        coupon.setActive(
                request.isActive()
        );

        return mapToResponse(
                couponRepository.save(coupon)
        );

    }

    public void deactivate(
            Long id
    ) {

        Coupon coupon =
                couponRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "کد تخفیف پیدا نشد"
                                )
                        );

        coupon.setActive(false);

        couponRepository.save(coupon);
    }

    public void delete(
            Long id
    ) {

        Coupon coupon =
                couponRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "کد تخفیف پیدا نشد"
                                )
                        );

        /*
         * Do not physically delete coupons that
         * may already be referenced by CouponUsage.
         *
         * Disable instead.
         */
        coupon.setActive(false);

        couponRepository.save(coupon);
    }

    private void validateCouponRequest(
            CouponRequest request
    ) {

        if (request.getDiscountType() == null) {

            throw new BadRequestException(
                    "نوع تخفیف الزامی است"
            );
        }

        if (request.getDiscountValue() == null
                || request.getDiscountValue()
                .compareTo(BigDecimal.ZERO) <= 0) {

            throw new BadRequestException(
                    "Discount value must be greater than zero"
            );
        }

        if (request.getDiscountType()
                == DiscountType.PERCENTAGE
                && request.getDiscountValue()
                .compareTo(BigDecimal.valueOf(100)) > 0) {

            throw new BadRequestException(
                    "Percentage discount cannot exceed 100"
            );
        }

        if (request.getStartsAt() != null
                && request.getExpiresAt() != null
                && !request.getStartsAt()
                .isBefore(request.getExpiresAt())) {

            throw new BadRequestException(
                    "Coupon start time must be before expiration time"
            );
        }

        if (request.getPerUserLimit() != null
                && request.getPerUserLimit() < 1) {

            throw new BadRequestException(
                    "Per-user limit must be at least 1"
            );
        }
    }

}