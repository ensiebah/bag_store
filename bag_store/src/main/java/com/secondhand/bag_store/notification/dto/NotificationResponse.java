package com.secondhand.bag_store.notification.dto;

import com.secondhand.bag_store.notification.entity.NotificationType;

import java.time.LocalDateTime;

/**
 * No NotificationRequest exists - notifications are created by the
 * backend itself (e.g. OrderService fires one when status changes),
 * never submitted by a client. The only client-facing write is
 * "mark as read", which just needs the notification id in the URL,
 * not a body - so it doesn't need a DTO.
 */
public class NotificationResponse {

    private long id;
    private String title;
    private String message;
    private NotificationType type;
    private boolean read;
    private LocalDateTime createdAt;

    public NotificationResponse() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}