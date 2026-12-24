package com.secondhand.bag_store.ai.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * What the client sends when the user types a chat message.
 * senderType is NOT here - the service always sets it to USER for
 * anything coming from this endpoint; the AI's replies are created
 * server-side as separate ChatMessage rows with senderType = AI.
 */
public class ChatMessageRequest {

    @NotBlank(message = "متن پیام الزامی است")
    private String content;

    public ChatMessageRequest() {
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}