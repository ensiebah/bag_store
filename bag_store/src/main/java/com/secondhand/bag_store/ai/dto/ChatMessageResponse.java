package com.secondhand.bag_store.ai.dto;

import com.secondhand.bag_store.ai.entity.ChatMessage;

import java.time.LocalDateTime;

public class ChatMessageResponse {

    private long id;
    private ChatMessage.SenderType senderType;
    private String content;
    private LocalDateTime createdAt;

    public ChatMessageResponse() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public ChatMessage.SenderType getSenderType() {
        return senderType;
    }

    public void setSenderType(ChatMessage.SenderType senderType) {
        this.senderType = senderType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}