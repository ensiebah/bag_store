CREATE TABLE customizable_bag_models (
    id               BIGSERIAL PRIMARY KEY,
    name             VARCHAR(150) NOT NULL,
    slug             VARCHAR(170) NOT NULL,
    description      VARCHAR(1000),
    base_price       NUMERIC(12,2) NOT NULL,
    base_image_url   VARCHAR(500),
    active           BOOLEAN      NOT NULL DEFAULT TRUE,
    display_order    INTEGER      NOT NULL DEFAULT 0,
    created_at       TIMESTAMP    NOT NULL,
    updated_at       TIMESTAMP    NOT NULL,
    CONSTRAINT uk_bag_model_slug UNIQUE (slug)
);

-- type: matches CustomizationOptionType enum (COLOR, MATERIAL,
-- HARDWARE, STRAP, HANDLE, OTHER).
-- layer_key: which visual layer slot this option paints (e.g.
-- "body", "hardware", "strap") - the frontend stacks layers by
-- display_order, so options closer to 0 render first (bottom),
-- higher values render on top.
CREATE TABLE customization_options (
    id               BIGSERIAL PRIMARY KEY,
    model_id         BIGINT       NOT NULL REFERENCES customizable_bag_models(id),
    name             VARCHAR(100) NOT NULL,
    type             VARCHAR(30)  NOT NULL,
    layer_key        VARCHAR(50)  NOT NULL,
    display_order    INTEGER      NOT NULL DEFAULT 0,
    active           BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMP    NOT NULL,
    updated_at       TIMESTAMP    NOT NULL
);

CREATE INDEX idx_customization_option_model ON customization_options(model_id);

-- Each value carries its OWN layer image - this is what makes the
-- system layer-based instead of needing one flattened image per
-- combination: picking "Brown" for the body option just swaps in
-- this row's layer_image_url on top of the model's base_image_url.
CREATE TABLE customization_option_values (
    id                 BIGSERIAL PRIMARY KEY,
    option_id          BIGINT       NOT NULL REFERENCES customization_options(id),
    name               VARCHAR(100) NOT NULL,
    color_hex          VARCHAR(20),
    additional_price   NUMERIC(12,2) NOT NULL DEFAULT 0,
    layer_image_url    VARCHAR(500),
    display_order      INTEGER      NOT NULL DEFAULT 0,
    active             BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at         TIMESTAMP    NOT NULL,
    updated_at         TIMESTAMP    NOT NULL
);

CREATE INDEX idx_customization_option_value_option ON customization_option_values(option_id);
