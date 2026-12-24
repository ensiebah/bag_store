package com.secondhand.bag_store.review.controller;

import com.secondhand.bag_store.review.dto.ReviewResponse;
import com.secondhand.bag_store.review.service.ReviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/reviews")
@PreAuthorize("hasRole('ADMIN')")
public class AdminReviewController {

    private final ReviewService reviewService;

    public AdminReviewController(
            ReviewService reviewService
    ) {
        this.reviewService = reviewService;
    }

    @GetMapping("/pending")
    public ResponseEntity<Page<ReviewResponse>> getPending(
            @PageableDefault(size = 20)
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                reviewService.getPendingReviews(
                        pageable
                )
        );
    }

    @PatchMapping("/{reviewId}/approve")
    public ResponseEntity<ReviewResponse> approve(
            @PathVariable Long reviewId
    ) {

        return ResponseEntity.ok(
                reviewService.approve(
                        reviewId
                )
        );
    }

    @PatchMapping("/{reviewId}/reject")
    public ResponseEntity<ReviewResponse> reject(
            @PathVariable Long reviewId
    ) {

        return ResponseEntity.ok(
                reviewService.reject(
                        reviewId
                )
        );
    }
}