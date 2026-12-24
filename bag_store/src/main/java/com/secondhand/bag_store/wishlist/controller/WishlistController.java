package com.secondhand.bag_store.wishlist.controller;

import com.secondhand.bag_store.user.service.UserService;
import com.secondhand.bag_store.wishlist.dto.WishlistItemRequest;
import com.secondhand.bag_store.wishlist.dto.WishlistResponse;
import com.secondhand.bag_store.wishlist.service.WishlistService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;
    private final UserService userService;

    public WishlistController(
            WishlistService wishlistService,
            UserService userService
    ) {
        this.wishlistService = wishlistService;
        this.userService = userService;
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

    @GetMapping
    public ResponseEntity<WishlistResponse> getWishlist(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                wishlistService.getWishlist(
                        currentUserId(authentication)
                )
        );
    }

    @PostMapping("/items")
    public ResponseEntity<WishlistResponse> addProduct(
            Authentication authentication,
            @Valid @RequestBody WishlistItemRequest request
    ) {

        return ResponseEntity.ok(
                wishlistService.addProduct(
                        currentUserId(authentication),
                        request
                )
        );
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<WishlistResponse> removeProduct(
            Authentication authentication,
            @PathVariable Long productId
    ) {

        return ResponseEntity.ok(
                wishlistService.removeProduct(
                        currentUserId(authentication),
                        productId
                )
        );
    }
}