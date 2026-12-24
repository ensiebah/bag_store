package com.secondhand.bag_store.review.controller;

import com.secondhand.bag_store.review.dto.ReviewRequest;
import com.secondhand.bag_store.review.dto.ReviewResponse;
import com.secondhand.bag_store.review.service.ReviewService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.secondhand.bag_store.user.service.UserService;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final UserService userService;

    public ReviewController(
            ReviewService reviewService,
            UserService userService
    ) {
        this.reviewService = reviewService;
        this.userService = userService;
    }

    private Long currentUserId(
            Authentication authentication
    ) {

        return userService
                .getUserByEmail(authentication.getName())
                .getId();
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<Page<ReviewResponse>> getApprovedReviews(
            @PathVariable Long productId,
            @PageableDefault(size = 20)
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                reviewService.getApprovedReviews(
                        productId,
                        pageable
                )
        );
    }

    @PostMapping
    public ResponseEntity<ReviewResponse> create(
            Authentication authentication,
            @Valid @RequestBody ReviewRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        reviewService.create(
                                currentUserId(authentication),
                                request
                        )
                );
    }




}