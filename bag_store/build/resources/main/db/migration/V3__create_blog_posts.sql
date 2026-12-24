CREATE TABLE blog_posts (
    id               BIGSERIAL PRIMARY KEY,
    title            VARCHAR(200) NOT NULL,
    slug             VARCHAR(220) NOT NULL,
    excerpt          VARCHAR(500),
    content          TEXT         NOT NULL,
    cover_image_url  VARCHAR(500),
    published        BOOLEAN      NOT NULL DEFAULT FALSE,
    published_at     TIMESTAMP,
    author_id        BIGINT       NOT NULL REFERENCES users(id),
    created_at       TIMESTAMP    NOT NULL,
    updated_at       TIMESTAMP    NOT NULL,
    CONSTRAINT uk_blog_post_slug UNIQUE (slug)
);

CREATE INDEX idx_blog_post_published ON blog_posts(published, published_at);
