package com.secondhand.bag_store.content.dto;

import java.time.LocalDateTime;

public class SiteContentResponse {

    private String pageKey;
    private String title;
    private String body;
    private LocalDateTime updatedAt;

    public SiteContentResponse() {
    }

    public SiteContentResponse(String pageKey, String title, String body, LocalDateTime updatedAt) {
        this.pageKey = pageKey;
        this.title = title;
        this.body = body;
        this.updatedAt = updatedAt;
    }

    public String getPageKey() {
        return pageKey;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
