package com.secondhand.bag_store.auth.controller;

import com.secondhand.bag_store.auth.dto.ForgotPasswordRequest;
import com.secondhand.bag_store.auth.dto.ResetPasswordRequest;
import com.secondhand.bag_store.auth.service.AuthService;
import com.secondhand.bag_store.user.dto.LoginRequest;
import com.secondhand.bag_store.user.dto.LoginResponse;
import com.secondhand.bag_store.user.dto.RegisterRequest;
import com.secondhand.bag_store.user.dto.UpdateProfileRequest;
import com.secondhand.bag_store.user.dto.UserResponse;
import com.secondhand.bag_store.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(Authentication authentication) {
        return ResponseEntity.ok(
                userService.getUserByEmail(authentication.getName())
        );
    }

    @PatchMapping("/me")
    public ResponseEntity<UserResponse> updateMe(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        UserResponse currentUser = userService.getUserByEmail(authentication.getName());

        return ResponseEntity.ok(
                userService.updateProfile(currentUser.getId(), request)
        );
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {
        authService.forgotPassword(request.getEmail());

        return ResponseEntity.ok(
                Map.of("message", "اگر این ایمیل ثبت شده باشد، لینک بازیابی رمز عبور ارسال شد.")
        );
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        authService.resetPassword(request.getToken(), request.getNewPassword());

        return ResponseEntity.ok(
                Map.of("message", "رمز عبور با موفقیت تغییر کرد. اکنون می‌توانید وارد شوید.")
        );
    }

    @GetMapping("/verify-email")
    public ResponseEntity<Map<String, String>> verifyEmail(
            @RequestParam String token
    ) {
        authService.verifyEmail(token);

        return ResponseEntity.ok(
                Map.of("message", "ایمیل با موفقیت تایید شد.")
        );
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<Map<String, String>> resendVerification(
            Authentication authentication
    ) {
        authService.resendVerificationEmail(authentication.getName());

        return ResponseEntity.ok(
                Map.of("message", "ایمیل تایید ارسال شد.")
        );
    }
}
