ALTER TABLE users
    ADD COLUMN email_verified BOOLEAN NOT NULL DEFAULT FALSE;

-- Existing accounts predate the verification feature - don't make
-- them look unverified retroactively.
UPDATE users SET email_verified = TRUE;

CREATE TABLE verification_tokens (
    id          BIGSERIAL PRIMARY KEY,
    token       VARCHAR(100) NOT NULL,
    type        VARCHAR(30)  NOT NULL,
    expires_at  TIMESTAMP    NOT NULL,
    used        BOOLEAN      NOT NULL DEFAULT FALSE,
    user_id     BIGINT       NOT NULL REFERENCES users(id),
    created_at  TIMESTAMP    NOT NULL,
    updated_at  TIMESTAMP    NOT NULL,
    CONSTRAINT uk_verification_token UNIQUE (token)
);

CREATE INDEX idx_verification_token_user ON verification_tokens(user_id);
