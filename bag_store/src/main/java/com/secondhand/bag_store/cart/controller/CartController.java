package com.secondhand.bag_store.cart.controller;

import com.secondhand.bag_store.cart.dto.AddCustomizedCartItemRequest;
import com.secondhand.bag_store.cart.dto.CartItemRequest;
import com.secondhand.bag_store.cart.dto.CartResponse;
import com.secondhand.bag_store.cart.service.CartService;
import com.secondhand.bag_store.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final UserService userService;

    public CartController(
            CartService cartService,
            UserService userService
    ) {
        this.cartService = cartService;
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
    public ResponseEntity<CartResponse> getCart(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                cartService.getCart(
                        currentUserId(authentication)
                )
        );
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(
            Authentication authentication,
            @Valid @RequestBody CartItemRequest request
    ) {

        return ResponseEntity.ok(
                cartService.addItem(
                        currentUserId(authentication),
                        request
                )
        );
    }

    @PostMapping("/items/customized")
    public ResponseEntity<CartResponse> addCustomizedItem(
            Authentication authentication,
            @Valid @RequestBody AddCustomizedCartItemRequest request
    ) {

        return ResponseEntity.ok(
                cartService.addCustomizedItem(
                        currentUserId(authentication),
                        request
                )
        );
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> updateItem(
            Authentication authentication,
            @PathVariable Long itemId,
            @RequestParam int quantity
    ) {

        return ResponseEntity.ok(
                cartService.updateItem(
                        currentUserId(authentication),
                        itemId,
                        quantity
                )
        );
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> removeItem(
            Authentication authentication,
            @PathVariable Long itemId
    ) {

        return ResponseEntity.ok(
                cartService.removeItem(
                        currentUserId(authentication),
                        itemId
                )
        );
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(
            Authentication authentication
    ) {

        cartService.clearCart(
                currentUserId(authentication)
        );

        return ResponseEntity.noContent().build();
    }
}