-- یک آیتم سبد خرید حالا می‌تواند یکی از این دو حالت را داشته باشد:
--   ۱) یک واریانت محصول عادی (رفتار قبلی، بدون تغییر)
--   ۲) یک کیف سفارشی‌سازی‌شده (مدل + مجموعه‌ای از مقادیر گزینه‌های انتخابی)
-- برای همین variant_id باید nullable شود و یک ستون جدید customized_model_id
-- اضافه می‌شود. CHECK تضمین می‌کند دقیقاً یکی از این دو همیشه پر باشد،
-- نه هر دو و نه هیچ‌کدام.

ALTER TABLE cart_items
    ALTER COLUMN variant_id DROP NOT NULL;

ALTER TABLE cart_items
    ADD COLUMN customized_model_id BIGINT REFERENCES customizable_bag_models(id);

ALTER TABLE cart_items
    ADD CONSTRAINT chk_cart_item_exactly_one_type
    CHECK (
        (variant_id IS NOT NULL AND customized_model_id IS NULL)
        OR
        (variant_id IS NULL AND customized_model_id IS NOT NULL)
    );

CREATE INDEX idx_cart_item_customized_model ON cart_items(customized_model_id);

-- مقادیر انتخاب‌شده برای یک آیتم سفارشی (مثلاً: رنگ = قهوه‌ای،
-- آهنی‌آلات = طلایی، دسته = چرمی). هر ردیف یعنی «این آیتم سبد خرید،
-- این مقدارِ این گزینه را انتخاب کرده».
CREATE TABLE cart_item_customization_values (
    id               BIGSERIAL PRIMARY KEY,
    cart_item_id     BIGINT NOT NULL REFERENCES cart_items(id) ON DELETE CASCADE,
    option_value_id  BIGINT NOT NULL REFERENCES customization_option_values(id),
    created_at       TIMESTAMP NOT NULL,
    updated_at       TIMESTAMP NOT NULL,
    CONSTRAINT uk_cart_item_customization_value UNIQUE (cart_item_id, option_value_id)
);

CREATE INDEX idx_cart_item_customization_cart_item ON cart_item_customization_values(cart_item_id);
