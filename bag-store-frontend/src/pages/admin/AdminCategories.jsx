import { useEffect, useState } from 'react';
import AdminNav from '../../components/admin/AdminNav.jsx';
import { fetchCategories, createCategory, deleteCategory } from '../../api/categoryApi';
import { uploadImage } from '../../api/uploadApi';
import { resolveImageUrl } from '../../utils/format';

// Turns "کیف دستی زنانه" or "Leather Bags" into a URL-safe slug.
// Admin can still edit the result by hand before submitting.
function slugify(text) {
  return text
    .trim()
    .toLowerCase()
    .replace(/\s+/g, '-')
    .replace(/[^a-z0-9\u0600-\u06FF-]/g, '');
}

const emptyForm = { name: '', slug: '', description: '', imageUrl: '', parentId: '' };

export default function AdminCategories() {
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [form, setForm] = useState(emptyForm);
  const [submitting, setSubmitting] = useState(false);
  const [slugTouched, setSlugTouched] = useState(false);
  const [uploadingFile, setUploadingFile] = useState(false);

  useEffect(() => {
    load();
  }, []);

  async function load() {
    setLoading(true);
    setError('');
    try {
      const res = await fetchCategories();
      setCategories(res.data);
    } catch (err) {
      setError('دریافت دسته‌بندی‌ها با خطا مواجه شد.');
    } finally {
      setLoading(false);
    }
  }

  async function handleFileSelected(e) {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;

    setError('');
    setUploadingFile(true);
    try {
      const res = await uploadImage(file);
      setForm((f) => ({ ...f, imageUrl: res.data.url }));
    } catch (err) {
      setError(err.response?.data?.message || 'آپلود تصویر با خطا مواجه شد.');
    } finally {
      setUploadingFile(false);
    }
  }

  function handleNameChange(value) {
    setForm((f) => ({
      ...f,
      name: value,
      slug: slugTouched ? f.slug : slugify(value),
    }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await createCategory({
        name: form.name,
        slug: form.slug,
        description: form.description || undefined,
        imageUrl: form.imageUrl || undefined,
        parentId: form.parentId ? Number(form.parentId) : null,
        active: true,
      });
      setForm(emptyForm);
      setSlugTouched(false);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'ساخت دسته‌بندی با خطا مواجه شد.');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDelete(id) {
    if (!window.confirm('این دسته‌بندی حذف شود؟')) return;
    setError('');
    try {
      await deleteCategory(id);
      load();
    } catch (err) {
      setError(
        err.response?.data?.message ||
          'حذف ناموفق بود (احتمالاً محصولی به این دسته‌بندی وصل است).'
      );
    }
  }

  return (
    <div className="mx-auto max-w-4xl px-4 py-8">
      <h1 className="mb-1 text-xl font-semibold">پنل مدیریت</h1>
      <AdminNav />

      <h2 className="mb-3 text-lg font-medium">دسته‌بندی‌ها</h2>

      {error && (
        <p className="mb-4 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
      )}

      <form
        onSubmit={handleSubmit}
        className="mb-6 grid gap-3 rounded border bg-white p-4 sm:grid-cols-2"
      >
        <div>
          <label className="mb-1 block text-sm font-medium">نام دسته‌بندی *</label>
          <input
            required
            value={form.name}
            onChange={(e) => handleNameChange(e.target.value)}
            className="w-full rounded border px-3 py-2"
            placeholder="مثلاً کیف دستی"
          />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">اسلاگ (slug) *</label>
          <input
            required
            value={form.slug}
            onChange={(e) => {
              setSlugTouched(true);
              setForm((f) => ({ ...f, slug: e.target.value }));
            }}
            className="w-full rounded border px-3 py-2"
            placeholder="handbags"
          />
        </div>

        <div className="sm:col-span-2">
          <label className="mb-1 block text-sm font-medium">توضیحات</label>
          <input
            value={form.description}
            onChange={(e) => setForm((f) => ({ ...f, description: e.target.value }))}
            className="w-full rounded border px-3 py-2"
          />
        </div>

        <div className="sm:col-span-2">
          <label className="mb-1 block text-sm font-medium">تصویر دسته‌بندی</label>
          <div className="flex flex-wrap items-center gap-3">
            {form.imageUrl && (
              <img
                src={resolveImageUrl(form.imageUrl)}
                alt=""
                className="h-12 w-12 rounded border object-cover"
              />
            )}
            <label className="cursor-pointer rounded border bg-white px-3 py-1.5 text-sm hover:bg-gray-50">
              {uploadingFile ? 'در حال آپلود...' : '📁 آپلود از کامپیوتر'}
              <input
                type="file"
                accept="image/jpeg,image/png,image/webp,image/gif"
                onChange={handleFileSelected}
                disabled={uploadingFile}
                className="hidden"
              />
            </label>
            <input
              value={form.imageUrl}
              onChange={(e) => setForm((f) => ({ ...f, imageUrl: e.target.value }))}
              className="min-w-[200px] flex-1 rounded border px-3 py-2"
              placeholder="یا آدرس URL بچسبون"
            />
          </div>
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">دسته‌ی والد (اختیاری)</label>
          <select
            value={form.parentId}
            onChange={(e) => setForm((f) => ({ ...f, parentId: e.target.value }))}
            className="w-full rounded border px-3 py-2"
          >
            <option value="">— بدون والد (سطح اول) —</option>
            {categories.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name}
              </option>
            ))}
          </select>
        </div>

        <div className="sm:col-span-2">
          <button
            type="submit"
            disabled={submitting}
            className="rounded bg-gray-900 px-4 py-2 text-white disabled:opacity-50"
          >
            {submitting ? 'در حال ثبت...' : 'افزودن دسته‌بندی'}
          </button>
        </div>
      </form>

      {loading ? (
        <p className="text-gray-500">در حال بارگذاری...</p>
      ) : categories.length === 0 ? (
        <p className="text-gray-500">هنوز دسته‌بندی‌ای ثبت نشده.</p>
      ) : (
        <div className="divide-y rounded border bg-white">
          {categories.map((c) => (
            <div key={c.id} className="flex items-center gap-3 p-3">
              <div className="h-10 w-10 shrink-0 overflow-hidden rounded bg-gray-100">
                {c.imageUrl && (
                  <img
                    src={resolveImageUrl(c.imageUrl)}
                    alt=""
                    className="h-full w-full object-cover"
                  />
                )}
              </div>
              <div className="flex-1">
                <p className="font-medium">{c.name}</p>
                <p className="text-xs text-gray-500">{c.slug}</p>
              </div>
              <button
                onClick={() => handleDelete(c.id)}
                className="text-sm text-red-600 underline"
              >
                حذف
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
