package com.secondhand.bag_store.notification.controller;

import com.secondhand.bag_store.notification.dto.NotificationResponse;
import com.secondhand.bag_store.notification.service.NotificationService;
import com.secondhand.bag_store.user.service.UserService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationController(
            NotificationService notificationService,
            UserService userService
    ) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    private Long currentUserId(
            Authentication authentication
    ) {

        return userService
                .getUserByEmail(authentication.getName())
                .getId();
    }

    @GetMapping
    public ResponseEntity<Page<NotificationResponse>> getNotifications(
            Authentication authentication,
            @PageableDefault(size = 20)
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                notificationService.getUserNotifications(
                        currentUserId(authentication),
                        pageable
                )
        );
    }

    @GetMapping("/unread")
    public ResponseEntity<Page<NotificationResponse>> getUnread(
            Authentication authentication,
            @PageableDefault(size = 20)
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                notificationService.getUnreadNotifications(
                        currentUserId(authentication),
                        pageable
                )
        );
    }

    @GetMapping("/unread/count")
    public ResponseEntity<Long> getUnreadCount(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                notificationService.getUnreadCount(
                        currentUserId(authentication)
                )
        );
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(
            Authentication authentication,
            @PathVariable Long notificationId
    ) {

        notificationService.markAsRead(
                currentUserId(authentication),
                notificationId
        );

        return ResponseEntity.noContent().build();
    }
}