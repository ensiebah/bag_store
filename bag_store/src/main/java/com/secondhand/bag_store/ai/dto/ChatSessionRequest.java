package com.secondhand.bag_store.ai.dto;

import jakarta.validation.constraints.Size;

public class ChatSessionRequest {

    @Size(max = 150, message = "عنوان گفتگو نباید بیشتر از ۱۵۰ کاراکتر باشد")
    private String title; // optional - can default to "New chat" in the service

    public ChatSessionRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}