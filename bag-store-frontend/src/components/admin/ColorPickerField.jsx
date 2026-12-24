import { COLOR_PALETTE, colorToHex, isValidHex, normalizeHex } from '../../utils/colors';

/**
 * انتخاب رنگ محصول در پنل ادمین.
 *
 * دو مقدار را با هم مدیریت می‌کند:
 *  - colorName: نام فارسی رنگ (همان چیزی که به مشتری نشان داده می‌شود
 *    و فیلتر فروشگاه بر اساسش گروه‌بندی می‌کند)
 *  - colorHex: کد رنگ واقعی که همان دایره‌ی رنگی فیلتر را می‌سازد
 *
 * کلیک روی یکی از رنگ‌های آماده هر دو را با هم ست می‌کند. اگر ادمین
 * نام رنگ سفارشی بنویسد و هنوز رنگی انتخاب نکرده باشد، یک حدس اولیه از
 * روی نام زده می‌شود که بعداً با پالت قابل اصلاح است.
 */
export default function ColorPickerField({
  colorName,
  colorHex,
  onColorNameChange,
  onColorHexChange,
}) {
  const effectiveHex = normalizeHex(colorHex) || normalizeHex(colorToHex(colorName)) || '#8a8580';
  const hexIsCustom = Boolean(colorHex) && !isValidHex(colorHex);

  function pickPreset(preset) {
    onColorNameChange(preset.label);
    onColorHexChange(preset.hex);
  }

  function handleNameChange(e) {
    const name = e.target.value;
    onColorNameChange(name);
    // فقط وقتی ادمین هنوز رنگی انتخاب نکرده، از روی نام حدس بزن —
    // تا انتخاب دستی‌اش را بازنویسی نکنیم.
    if (!colorHex) {
      const guess = normalizeHex(colorToHex(name));
      if (guess) onColorHexChange(guess);
    }
  }

  return (
    <div>
      <label className="mb-1 block text-sm font-medium">رنگ</label>

      <div className="flex items-center gap-2">
        <input
          value={colorName}
          onChange={handleNameChange}
          placeholder="مثلاً: قهوه‌ای"
          className="w-full rounded border px-3 py-2"
        />
        <input
          type="color"
          value={effectiveHex}
          onChange={(e) => onColorHexChange(e.target.value)}
          title="انتخاب رنگ از پالت"
          aria-label="انتخاب کد رنگ"
          className="h-10 w-12 shrink-0 cursor-pointer rounded border bg-white p-1"
        />
      </div>

      <div className="mt-2 flex flex-wrap gap-1.5">
        {COLOR_PALETTE.map((preset) => {
          const selected =
            normalizeHex(colorHex) === normalizeHex(preset.hex) ||
            colorName === preset.label;
          return (
            <button
              key={preset.key}
              type="button"
              onClick={() => pickPreset(preset)}
              title={preset.label}
              aria-label={preset.label}
              aria-pressed={selected}
              className={`h-6 w-6 rounded-full border transition ${
                selected
                  ? 'border-gray-900 ring-2 ring-gray-900/30'
                  : 'border-gray-300 hover:border-gray-500'
              }`}
              style={{ backgroundColor: preset.hex }}
            />
          );
        })}
      </div>

      <div className="mt-2 flex items-center gap-2">
        <input
          value={colorHex || ''}
          onChange={(e) => onColorHexChange(e.target.value)}
          placeholder="#6b4f3a"
          dir="ltr"
          className={`w-32 rounded border px-2 py-1 font-mono text-xs ${
            hexIsCustom ? 'border-red-400' : ''
          }`}
        />
        <span className="text-xs text-gray-400">
          {hexIsCustom
            ? 'کد رنگ معتبر نیست (مثال: #6b4f3a)'
            : 'همین رنگ در فیلتر فروشگاه نمایش داده می‌شود.'}
        </span>
      </div>
    </div>
  );
}
