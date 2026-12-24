package com.secondhand.bag_store.coupon.controller;

import com.secondhand.bag_store.coupon.dto.CouponRequest;
import com.secondhand.bag_store.coupon.dto.CouponResponse;
import com.secondhand.bag_store.coupon.service.CouponService;
import jakarta.validation.Valid;
import org.springframework.boot.data.autoconfigure.web.DataWebProperties;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/coupons")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCouponController {

    private final CouponService couponService;

    public AdminCouponController(
            CouponService couponService
    ) {
        this.couponService = couponService;
    }

    /*
     * FIX: this used to cast the incoming Pageable to
     * org.springframework.boot...DataWebProperties.Pageable, which is an
     * unrelated Spring Boot *configuration-properties* class (used for
     * spring.data.web.pageable.* settings), not a pagination type. That
     * cast doesn't even compile - Pageable and DataWebProperties.Pageable
     * share no supertype. The fix is simply: don't cast it. Pageable is
     * already the right type to pass straight through.
     */
    @GetMapping
    public ResponseEntity<Page<CouponResponse>> getAll(
            @PageableDefault(size = 20)
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                couponService.getAll( pageable)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<CouponResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                couponService.getById(id)
        );
    }

    @PostMapping
    public ResponseEntity<CouponResponse> create(
            @Valid @RequestBody CouponRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        couponService.create(request)
                );
    }

    @PutMapping("/{id}")
    public ResponseEntity<CouponResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CouponRequest request
    ) {

        return ResponseEntity.ok(
                couponService.update(
                        id,
                        request
                )
        );
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivate(
            @PathVariable Long id
    ) {

        couponService.deactivate(id);

        return ResponseEntity.noContent()
                .build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {

        couponService.delete(id);

        return ResponseEntity.noContent()
                .build();
    }
}