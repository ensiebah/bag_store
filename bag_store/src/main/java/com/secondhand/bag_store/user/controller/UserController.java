package com.secondhand.bag_store.user.controller;

import com.secondhand.bag_store.user.dto.UpdateProfileRequest;
import com.secondhand.bag_store.user.dto.UserResponse;
import com.secondhand.bag_store.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(
            UserService userService
    ) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMe(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                userService.getUserByEmail(
                        authentication.getName()
                )
        );
    }

    @PatchMapping("/me")
    public ResponseEntity<UserResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request
    ) {

        UserResponse currentUser =
                userService.getUserByEmail(
                        authentication.getName()
                );

        return ResponseEntity.ok(
                userService.updateProfile(
                        currentUser.getId(),
                        request
                )
        );
    }
}