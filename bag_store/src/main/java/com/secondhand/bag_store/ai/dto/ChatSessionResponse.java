package com.secondhand.bag_store.ai.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ChatSessionResponse {

    private long id;
    private String title;
    private List<ChatMessageResponse> messages = new ArrayList<>();
    private LocalDateTime createdAt;

    public ChatSessionResponse() {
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

    public List<ChatMessageResponse> getMessages() {
        return messages;
    }

    public void setMessages(List<ChatMessageResponse> messages) {
        this.messages = messages;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}