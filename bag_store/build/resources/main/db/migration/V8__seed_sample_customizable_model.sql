-- داده‌ی نمونه برای تست کامل مسیر مشتری (گالری مدل‌ها -> سفارشی‌سازی
-- -> افزودن به سبد خرید) تا وقتی پنل ادمینِ مدیریت مدل/گزینه ساخته
-- شود. مسیر تصاویر واقعی نیست - وقتی asset واقعی آماده شد، همین
-- ردیف‌ها را ویرایش کنید یا (بعد از ساخت پنل ادمین) از آنجا مدیریت
-- کنید.

INSERT INTO customizable_bag_models
    (name, slug, description, base_price, base_image_url, active, display_order, created_at, updated_at)
VALUES
    (
        'کلاسیک ۰۱',
        'classic-01',
        'یک کیف دوشی کلاسیک که می‌توانید رنگ، آهنی‌آلات و دسته‌اش را خودتان انتخاب کنید.',
        4000000,
        '/uploads/customization/classic-01/base.png',
        TRUE,
        0,
        NOW(),
        NOW()
    );

-- گزینه‌ی رنگ بدنه
INSERT INTO customization_options
    (model_id, name, type, layer_key, display_order, active, created_at, updated_at)
SELECT id, 'رنگ بدنه', 'COLOR', 'body', 1, TRUE, NOW(), NOW()
FROM customizable_bag_models WHERE slug = 'classic-01';

INSERT INTO customization_option_values
    (option_id, name, color_hex, additional_price, layer_image_url, display_order, active, created_at, updated_at)
SELECT o.id, v.name, v.color_hex, v.additional_price, v.layer_image_url, v.display_order, TRUE, NOW(), NOW()
FROM customization_options o
CROSS JOIN (VALUES
    ('مشکی',    '#1a1a1a', 0,      '/uploads/customization/classic-01/body-black.png', 0),
    ('قهوه‌ای',  '#6b4f3a', 300000, '/uploads/customization/classic-01/body-brown.png', 1),
    ('کرم',     '#f0e6d3', 200000, '/uploads/customization/classic-01/body-cream.png', 2)
) AS v(name, color_hex, additional_price, layer_image_url, display_order)
WHERE o.model_id = (SELECT id FROM customizable_bag_models WHERE slug = 'classic-01')
  AND o.layer_key = 'body';

-- گزینه‌ی آهنی‌آلات
INSERT INTO customization_options
    (model_id, name, type, layer_key, display_order, active, created_at, updated_at)
SELECT id, 'آهنی‌آلات', 'HARDWARE', 'hardware', 2, TRUE, NOW(), NOW()
FROM customizable_bag_models WHERE slug = 'classic-01';

INSERT INTO customization_option_values
    (option_id, name, color_hex, additional_price, layer_image_url, display_order, active, created_at, updated_at)
SELECT o.id, v.name, v.color_hex, v.additional_price, v.layer_image_url, v.display_order, TRUE, NOW(), NOW()
FROM customization_options o
CROSS JOIN (VALUES
    ('طلایی', '#c9a227', 0,      '/uploads/customization/classic-01/hardware-gold.png', 0),
    ('نقره‌ای', '#b8b3ac', 0,     '/uploads/customization/classic-01/hardware-silver.png', 1)
) AS v(name, color_hex, additional_price, layer_image_url, display_order)
WHERE o.model_id = (SELECT id FROM customizable_bag_models WHERE slug = 'classic-01')
  AND o.layer_key = 'hardware';

-- گزینه‌ی دسته
INSERT INTO customization_options
    (model_id, name, type, layer_key, display_order, active, created_at, updated_at)
SELECT id, 'دسته', 'STRAP', 'strap', 3, TRUE, NOW(), NOW()
FROM customizable_bag_models WHERE slug = 'classic-01';

INSERT INTO customization_option_values
    (option_id, name, color_hex, additional_price, layer_image_url, display_order, active, created_at, updated_at)
SELECT o.id, v.name, v.color_hex, v.additional_price, v.layer_image_url, v.display_order, TRUE, NOW(), NOW()
FROM customization_options o
CROSS JOIN (VALUES
    ('دسته چرمی کوتاه', NULL, 0,      '/uploads/customization/classic-01/strap-short-leather.png', 0),
    ('بند بلند چرمی',   NULL, 250000, '/uploads/customization/classic-01/strap-long-leather.png', 1),
    ('زنجیر طلایی',     NULL, 450000, '/uploads/customization/classic-01/strap-chain.png', 2)
) AS v(name, color_hex, additional_price, layer_image_url, display_order)
WHERE o.model_id = (SELECT id FROM customizable_bag_models WHERE slug = 'classic-01')
  AND o.layer_key = 'strap';
