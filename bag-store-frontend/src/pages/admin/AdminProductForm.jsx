import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import AdminNav from '../../components/admin/AdminNav.jsx';
import { fetchCategories } from '../../api/categoryApi';
import { createProduct } from '../../api/adminProductApi';
import ColorPickerField from '../../components/admin/ColorPickerField.jsx';

function slugify(text) {
  return text
    .trim()
    .toLowerCase()
    .replace(/\s+/g, '-')
    .replace(/[^a-z0-9\u0600-\u06FF-]/g, '');
}

const emptyForm = {
  name: '',
  slug: '',
  description: '',
  price: '',
  discountedPrice: '',
  categoryId: '',
  brand: '',
  material: '',
  color: '',
  colorHex: '',
  dimensions: '',
  weight: '',
  active: true,
  featured: false,
};

export default function AdminProductForm() {
  const navigate = useNavigate();
  const [categories, setCategories] = useState([]);
  const [loadingCategories, setLoadingCategories] = useState(true);
  const [form, setForm] = useState(emptyForm);
  const [slugTouched, setSlugTouched] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchCategories()
      .then((res) => setCategories(res.data))
      .catch(() => setError('دریافت دسته‌بندی‌ها با خطا مواجه شد.'))
      .finally(() => setLoadingCategories(false));
  }, []);

  function handleNameChange(value) {
    setForm((f) => ({ ...f, name: value, slug: slugTouched ? f.slug : slugify(value) }));
  }

  function set(field) {
    return (e) => setForm((f) => ({ ...f, [field]: e.target.value }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');

    if (!form.categoryId) {
      setError('باید یک دسته‌بندی انتخاب کنی.');
      return;
    }

    setSubmitting(true);
    try {
      const res = await createProduct({
        name: form.name,
        slug: form.slug,
        description: form.description || undefined,
        price: Number(form.price),
        discountedPrice: form.discountedPrice ? Number(form.discountedPrice) : undefined,
        categoryId: Number(form.categoryId),
        brand: form.brand || undefined,
        material: form.material || undefined,
        color: form.color || undefined,
        colorHex: form.colorHex || undefined,
        dimensions: form.dimensions || undefined,
        weight: form.weight ? Number(form.weight) : undefined,
        active: form.active,
        featured: form.featured,
      });
      // Product is created but still has no images/variants - send the
      // admin straight to the edit page to finish the listing (that's
      // also where stock gets set, which is required before customers
      // can actually add it to cart).
      navigate(`/admin/products/${res.data.id}/edit`);
    } catch (err) {
      setError(err.response?.data?.message || 'ثبت محصول با خطا مواجه شد.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="mx-auto max-w-3xl px-4 py-8">
      <h1 className="mb-1 text-xl font-semibold">پنل مدیریت</h1>
      <AdminNav />

      <h2 className="mb-3 text-lg font-medium">ثبت آگهی جدید</h2>

      {!loadingCategories && categories.length === 0 && (
        <p className="mb-4 rounded bg-yellow-50 p-3 text-sm text-yellow-800">
          هنوز هیچ دسته‌بندی‌ای نساختی. اول{' '}
          <Link to="/admin/categories" className="underline">
            یک دسته‌بندی بساز
          </Link>
          ، بعد برگرد اینجا.
        </p>
      )}

      {error && (
        <p className="mb-4 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
      )}

      <form onSubmit={handleSubmit} className="grid gap-3 rounded border bg-white p-4 sm:grid-cols-2">
        <div className="sm:col-span-2">
          <label className="mb-1 block text-sm font-medium">نام محصول *</label>
          <input
            required
            value={form.name}
            onChange={(e) => handleNameChange(e.target.value)}
            className="w-full rounded border px-3 py-2"
            placeholder="مثلاً کیف چرم دست‌دوز مدل آوا"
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
          />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">دسته‌بندی *</label>
          <select
            required
            value={form.categoryId}
            onChange={set('categoryId')}
            className="w-full rounded border px-3 py-2"
          >
            <option value="">— انتخاب کن —</option>
            {categories.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name}
              </option>
            ))}
          </select>
        </div>

        <div className="sm:col-span-2">
          <label className="mb-1 block text-sm font-medium">توضیحات</label>
          <textarea
            value={form.description}
            onChange={set('description')}
            rows={3}
            className="w-full rounded border px-3 py-2"
          />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">قیمت (تومان) *</label>
          <input
            required
            type="number"
            min={0}
            value={form.price}
            onChange={set('price')}
            className="w-full rounded border px-3 py-2"
          />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">قیمت با تخفیف (اختیاری)</label>
          <input
            type="number"
            min={0}
            value={form.discountedPrice}
            onChange={set('discountedPrice')}
            className="w-full rounded border px-3 py-2"
          />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">برند</label>
          <input value={form.brand} onChange={set('brand')} className="w-full rounded border px-3 py-2" />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">جنس</label>
          <input value={form.material} onChange={set('material')} className="w-full rounded border px-3 py-2" />
        </div>

        <div className="sm:col-span-2">
          <ColorPickerField
            colorName={form.color}
            colorHex={form.colorHex}
            onColorNameChange={(v) => setForm((p) => ({ ...p, color: v }))}
            onColorHexChange={(v) => setForm((p) => ({ ...p, colorHex: v }))}
          />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">ابعاد</label>
          <input value={form.dimensions} onChange={set('dimensions')} className="w-full rounded border px-3 py-2" placeholder="30x20x10 cm" />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">وزن (کیلوگرم)</label>
          <input type="number" step="0.01" min={0} value={form.weight} onChange={set('weight')} className="w-full rounded border px-3 py-2" />
        </div>

        <div className="flex items-center gap-4 sm:col-span-2">
          <label className="flex items-center gap-2 text-sm">
            <input
              type="checkbox"
              checked={form.active}
              onChange={(e) => setForm((f) => ({ ...f, active: e.target.checked }))}
            />
            فعال (در فروشگاه نمایش داده شود)
          </label>
          <label className="flex items-center gap-2 text-sm">
            <input
              type="checkbox"
              checked={form.featured}
              onChange={(e) => setForm((f) => ({ ...f, featured: e.target.checked }))}
            />
            ویژه (Featured)
          </label>
        </div>

        <div className="sm:col-span-2">
          <button
            type="submit"
            disabled={submitting}
            className="rounded bg-gray-900 px-4 py-2 text-white disabled:opacity-50"
          >
            {submitting ? 'در حال ثبت...' : 'ثبت و ادامه (افزودن عکس و موجودی)'}
          </button>
        </div>
      </form>
    </div>
  );
}
