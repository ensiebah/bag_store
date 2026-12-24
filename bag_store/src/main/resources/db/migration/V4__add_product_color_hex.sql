-- رنگ واقعی محصول به صورت کد hex (مثل #6b4f3a) که ادمین هنگام ثبت
-- محصول از پالت رنگ انتخاب می‌کند. برای نمایش دایره‌ی رنگ در فیلتر
-- فروشگاه استفاده می‌شود.
ALTER TABLE products
    ADD COLUMN IF NOT EXISTS color_hex VARCHAR(9);
