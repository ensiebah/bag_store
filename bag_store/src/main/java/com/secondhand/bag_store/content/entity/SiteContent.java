package com.secondhand.bag_store.content.entity;

import com.secondhand.bag_store.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Simple editable-page-content storage: one row per static page
 * (about-us, contact-us, return-policy). Admins edit title/body from
 * the admin panel; the public site fetches by pageKey and falls back
 * to hardcoded defaults (see SiteContentService.DEFAULTS) whenever no
 * row exists yet, so the pages never render empty.
 */
@Entity
@Table(
        name = "site_contents",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_site_content_page_key", columnNames = "pageKey")
        }
)
public class SiteContent extends BaseEntity {

    @Column(nullable = false, length = 50)
    private String pageKey;

    @Column(length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String body;

    public SiteContent() {
    }

    public String getPageKey() {
        return pageKey;
    }

    public void setPageKey(String pageKey) {
        this.pageKey = pageKey;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }
}
