-- کد رنگ (hex) در سطح واریانت، چون یک محصول می‌تواند چند رنگ داشته
-- باشد و رنگ‌های متعدد به صورت واریانت ذخیره می‌شوند.
ALTER TABLE product_variants
    ADD COLUMN IF NOT EXISTS color_hex VARCHAR(9);
