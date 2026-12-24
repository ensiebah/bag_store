/**
 * پالت رنگ استاندارد چرم مقدم — منبع مشترک برای:
 *  - فیلتر پیشرفته فروشگاه (Shop.jsx)
 *  - انتخاب رنگ در جزئیات محصول (ProductDetail.jsx)
 *  - پالت انتخاب رنگ در فرم ثبت/ویرایش محصول (ادمین)
 *
 * نکته‌ی مهم: از این به بعد رنگی که ادمین هنگام ثبت محصول از پالت
 * انتخاب می‌کند (فیلد colorHex) اولویت دارد و مستقیماً در فیلتر
 * فروشگاه نمایش داده می‌شود. این فایل فقط زمانی استفاده می‌شود که
 * محصول colorHex نداشته باشد (محصولات قدیمی یا وقتی ادمین رنگ را
 * خالی گذاشته).
 */
export const COLOR_PALETTE = [
  { key: 'مشکی', hex: '#1a1a1a', label: 'مشکی' },
  { key: 'سفید', hex: '#f7f7f5', label: 'سفید' },
  { key: 'کرم', hex: '#f0e6d3', label: 'کرم' },
  { key: 'بژ', hex: '#d4c4a8', label: 'بژ' },
  { key: 'قهوه‌ای روشن', hex: '#c4a574', label: 'قهوه‌ای روشن' },
  { key: 'کاراملی', hex: '#b8956a', label: 'کاراملی' },
  { key: 'عسلی', hex: '#d4a574', label: 'عسلی' },
  { key: 'نسکافه‌ای', hex: '#a67c52', label: 'نسکافه‌ای' },
  { key: 'قهوه‌ای', hex: '#6b4f3a', label: 'قهوه‌ای' },
  { key: 'قهوه‌ای تیره', hex: '#4a3428', label: 'قهوه‌ای تیره' },
  { key: 'شکلاتی', hex: '#3d2b1f', label: 'شکلاتی' },
  { key: 'بورگاندی', hex: '#6e3f42', label: 'بورگاندی' },
  { key: 'زرشکی', hex: '#6e1f1f', label: 'زرشکی' },
  { key: 'قرمز', hex: '#b3261e', label: 'قرمز' },
  { key: 'صورتی', hex: '#d98ba0', label: 'صورتی' },
  { key: 'نارنجی', hex: '#c96a34', label: 'نارنجی' },
  { key: 'زرد', hex: '#d9b23c', label: 'زرد' },
  { key: 'طلایی', hex: '#c9a227', label: 'طلایی' },
  { key: 'سبز لجنی', hex: '#5c6b4a', label: 'سبز لجنی' },
  { key: 'زیتونی', hex: '#6b7a4f', label: 'زیتونی' },
  { key: 'سبز', hex: '#54634f', label: 'سبز' },
  { key: 'فیروزه‌ای', hex: '#3f8a8a', label: 'فیروزه‌ای' },
  { key: 'آبی', hex: '#3f5b76', label: 'آبی' },
  { key: 'آبی نفتی', hex: '#2c3e50', label: 'آبی نفتی' },
  { key: 'سورمه‌ای', hex: '#1e2a3a', label: 'سورمه‌ای' },
  { key: 'بنفش', hex: '#6c5286', label: 'بنفش' },
  { key: 'یاسی', hex: '#9a8bb0', label: 'یاسی' },
  { key: 'خاکستری', hex: '#8a8580', label: 'خاکستری' },
  { key: 'نقره‌ای', hex: '#c0c0c0', label: 'نقره‌ای' },
];

/**
 * رنگ ثابت (نه تصادفی) برای نام رنگ‌هایی که در پالت نیستند. قبلاً همه‌ی
 * این رنگ‌ها یک خاکستری/قهوه‌ای یکسان می‌گرفتند و همین باعث می‌شد مثلاً
 * «قرمز» دایره‌ی قهوه‌ای نشان بدهد.
 */
export function fallbackHexFor(name) {
  let hash = 0;
  const text = String(name || '');
  for (let i = 0; i < text.length; i += 1) {
    hash = (hash * 31 + text.charCodeAt(i)) >>> 0;
  }
  return `hsl(${hash % 360}, 32%, 46%)`;
}

/** حدس زدن کد رنگ از روی نام فارسی (فقط وقتی colorHex نداریم). */
export function colorToHex(name) {
  if (!name) return fallbackHexFor('');
  const n = String(name).trim();
  const exact = COLOR_PALETTE.find((c) => c.key === n || c.label === n);
  if (exact) return exact.hex;
  const soft = COLOR_PALETTE.find(
    (c) => n.includes(c.key) || c.key.includes(n) || n.includes(c.label)
  );
  return soft?.hex || fallbackHexFor(n);
}

/** نام قدیمی‌تر همین تابع که در Shop.jsx استفاده می‌شد. */
export const resolveColorHex = colorToHex;

/** لیست پیش‌فرض دایره‌های رنگ وقتی هنوز محصولی در دیتابیس نیست. */
export const COLOR_SWATCHES = COLOR_PALETTE;

/** درست بودن قالب «#abc» یا «#aabbcc». */
export function isValidHex(value) {
  return /^#(?:[0-9a-fA-F]{3}|[0-9a-fA-F]{6})$/.test(value || '');
}

/** تبدیل «#abc» به «#aabbcc» تا <input type="color"> همیشه مقدار معتبر بگیرد. */
export function normalizeHex(value) {
  if (!isValidHex(value)) return null;
  const hex = String(value).toLowerCase();
  if (hex.length === 4) {
    return `#${hex[1]}${hex[1]}${hex[2]}${hex[2]}${hex[3]}${hex[3]}`;
  }
  return hex;
}
