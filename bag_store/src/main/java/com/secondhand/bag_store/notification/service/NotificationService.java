package com.secondhand.bag_store.notification.service;

import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.notification.dto.NotificationResponse;
import com.secondhand.bag_store.notification.entity.Notification;
import com.secondhand.bag_store.notification.entity.NotificationType;
import com.secondhand.bag_store.notification.repository.NotificationRepository;
import com.secondhand.bag_store.user.entity.User;
import com.secondhand.bag_store.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getUserNotifications(
            Long userId,
            Pageable pageable
    ) {

        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(
                        userId,
                        pageable
                )
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getUnreadNotifications(
            Long userId,
            Pageable pageable
    ) {

        return notificationRepository
                .findByUserIdAndReadFalseOrderByCreatedAtDesc(
                        userId,
                        pageable
                )
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(
            Long userId
    ) {

        return notificationRepository
                .countByUserIdAndReadFalse(
                        userId
                );
    }

    public NotificationResponse create(
            Long userId,
            String title,
            String message,
            NotificationType type
    ) {

        if (title == null
                || title.isBlank()) {

            throw new BadRequestException(
                    "عنوان اعلان الزامی است"
            );
        }

        if (message == null
                || message.isBlank()) {

            throw new BadRequestException(
                    "متن اعلان الزامی است"
            );
        }

        if (type == null) {
            throw new BadRequestException(
                    "Notification type is required"
            );
        }

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "کاربر پیدا نشد"
                                )
                        );

        Notification notification =
                new Notification();

        notification.setTitle(
                title.trim()
        );

        notification.setMessage(
                message.trim()
        );

        notification.setType(type);

        notification.setRead(false);

        notification.setUser(user);

        Notification saved =
                notificationRepository.save(
                        notification
                );

        return mapToResponse(saved);
    }

    public void markAsRead(
            Long userId,
            Long notificationId
    ) {

        Notification notification =
                notificationRepository.findById(
                        notificationId
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Notification not found"
                        )
                );

        if (notification.getUser().getId()
                != userId) {

            throw new BadRequestException(
                    "You cannot modify this notification"
            );
        }

        notification.setRead(true);
    }

    private NotificationResponse mapToResponse(
            Notification notification
    ) {

        NotificationResponse response =
                new NotificationResponse();

        response.setId(
                notification.getId()
        );

        response.setTitle(
                notification.getTitle()
        );

        response.setMessage(
                notification.getMessage()
        );

        response.setType(
                notification.getType()
        );

        response.setRead(
                notification.isRead()
        );

        response.setCreatedAt(
                notification.getCreatedAt()
        );

        return response;
    }
}