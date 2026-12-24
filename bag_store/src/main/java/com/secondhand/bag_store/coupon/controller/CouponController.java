package com.secondhand.bag_store.coupon.controller;

import com.secondhand.bag_store.coupon.dto.CouponResponse;
import com.secondhand.bag_store.coupon.service.CouponService;
import com.secondhand.bag_store.user.service.UserService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/coupons")
public class CouponController {

    private final CouponService couponService;
    private final UserService userService;

    public CouponController(
            CouponService couponService,
            UserService userService
    ) {
        this.couponService = couponService;
        this.userService = userService;
    }

    private Long currentUserId(
            Authentication authentication
    ) {

        return userService
                .getUserByEmail(authentication.getName())
                .getId();
    }



    @GetMapping("/{code}/discount")
    public ResponseEntity<BigDecimal> calculateDiscount(
            Authentication authentication,
            @PathVariable String code,
            @RequestParam BigDecimal orderAmount
    ) {

        return ResponseEntity.ok(
                couponService.calculateDiscount(
                        currentUserId(authentication),
                        code,
                        orderAmount
                )
        );
    }

    @GetMapping("/{code}/validate")
    public ResponseEntity<Boolean> validateCoupon(
            Authentication authentication,
            @PathVariable String code,
            @RequestParam BigDecimal orderAmount
    ) {

        couponService.validateCoupon(
                currentUserId(authentication),
                code,
                orderAmount
        );

        return ResponseEntity.ok(true);
    }
}