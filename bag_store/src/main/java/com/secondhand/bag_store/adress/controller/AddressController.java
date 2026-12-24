package com.secondhand.bag_store.adress.controller;

import com.secondhand.bag_store.adress.dto.AddressRequest;
import com.secondhand.bag_store.adress.dto.AddressResponse;
import com.secondhand.bag_store.adress.service.AddressService;
import com.secondhand.bag_store.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;
    private final UserService userService;

    public AddressController(
            AddressService addressService,
            UserService userService
    ) {
        this.addressService = addressService;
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
    public ResponseEntity<List<AddressResponse>> getUserAddresses(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                addressService.getUserAddresses(
                        currentUserId(authentication)
                )
        );
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<AddressResponse> getAddress(
            Authentication authentication,
            @PathVariable Long addressId
    ) {

        return ResponseEntity.ok(
                addressService.getAddress(
                        currentUserId(authentication),
                        addressId
                )
        );
    }

    @PostMapping
    public ResponseEntity<AddressResponse> create(
            Authentication authentication,
            @Valid @RequestBody AddressRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        addressService.create(
                                currentUserId(authentication),
                                request
                        )
                );
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<AddressResponse> update(
            Authentication authentication,
            @PathVariable Long addressId,
            @Valid @RequestBody AddressRequest request
    ) {

        return ResponseEntity.ok(
                addressService.update(
                        currentUserId(authentication),
                        addressId,
                        request
                )
        );
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> delete(
            Authentication authentication,
            @PathVariable Long addressId
    ) {

        addressService.delete(
                currentUserId(authentication),
                addressId
        );

        return ResponseEntity.noContent().build();
    }
}