// Shared form body used by both AdminBlogForm (create) and
// AdminBlogEdit (edit) - keeps the two pages from drifting apart.
export default function BlogPostFormFields({ form, onChange }) {
  function handleChange(e) {
    const { name, value, type, checked } = e.target;
    onChange({ ...form, [name]: type === 'checkbox' ? checked : value });
  }

  return (
    <div className="space-y-3">
      <input
        name="title"
        placeholder="عنوان مطلب"
        value={form.title}
        onChange={handleChange}
        required
        className="w-full rounded border px-3 py-2"
      />
      <input
        name="slug"
        placeholder="اسلاگ (برای آدرس، مثلاً: راهنمای-خرید-کیف)"
        value={form.slug}
        onChange={handleChange}
        required
        className="w-full rounded border px-3 py-2"
      />
      <input
        name="excerpt"
        placeholder="خلاصه کوتاه (اختیاری، برای نمایش در لیست مطالب)"
        value={form.excerpt}
        onChange={handleChange}
        className="w-full rounded border px-3 py-2"
      />
      <input
        name="coverImageUrl"
        placeholder="آدرس تصویر کاور (اختیاری)"
        value={form.coverImageUrl}
        onChange={handleChange}
        className="w-full rounded border px-3 py-2"
      />
      <textarea
        name="content"
        placeholder="متن کامل مطلب"
        value={form.content}
        onChange={handleChange}
        required
        rows={12}
        className="w-full rounded border px-3 py-2"
      />
      <label className="flex items-center gap-2 text-sm">
        <input
          type="checkbox"
          name="published"
          checked={form.published}
          onChange={handleChange}
        />
        منتشر شود (در غیر این صورت به‌عنوان پیش‌نویس ذخیره می‌شود)
      </label>
    </div>
  );
}
