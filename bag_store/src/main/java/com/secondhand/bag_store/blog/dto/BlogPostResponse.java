package com.secondhand.bag_store.blog.dto;

import java.time.LocalDateTime;

public class BlogPostResponse {

    private long id;
    private String title;
    private String slug;
    private String excerpt;
    private String content;
    private String coverImageUrl;
    private boolean published;
    private LocalDateTime publishedAt;
    private String authorName;
    private LocalDateTime createdAt;

    public BlogPostResponse() {
    }

    public BlogPostResponse(
            long id,
            String title,
            String slug,
            String excerpt,
            String content,
            String coverImageUrl,
            boolean published,
            LocalDateTime publishedAt,
            String authorName,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.title = title;
        this.slug = slug;
        this.excerpt = excerpt;
        this.content = content;
        this.coverImageUrl = coverImageUrl;
        this.published = published;
        this.publishedAt = publishedAt;
        this.authorName = authorName;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSlug() {
        return slug;
    }

    public String getExcerpt() {
        return excerpt;
    }

    public String getContent() {
        return content;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public boolean isPublished() {
        return published;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public String getAuthorName() {
        return authorName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
