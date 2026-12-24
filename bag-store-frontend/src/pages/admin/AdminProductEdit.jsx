import { useEffect, useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import AdminNav from '../../components/admin/AdminNav.jsx';
import { fetchCategories } from '../../api/categoryApi';
import { fetchProductById } from '../../api/productApi';
import {
  updateProduct,
  addProductImage,
  deleteProductImage,
  addProductVariant,
  updateProductVariant,
  deleteProductVariant,
} from '../../api/adminProductApi';
import { formatPrice, resolveImageUrl } from '../../utils/format';
import { uploadImage } from '../../api/uploadApi';
import ColorPickerField from '../../components/admin/ColorPickerField.jsx';
import { colorToHex, normalizeHex } from '../../utils/colors';

const emptyVariant = { sku: '', color: '', colorHex: '', size: '', additionalPrice: '', stock: '' };

export default function AdminProductEdit() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [product, setProduct] = useState(null);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [info, setInfo] = useState('');

  const [form, setForm] = useState(null);
  const [savingDetails, setSavingDetails] = useState(false);

  const [imageUrl, setImageUrl] = useState('');
  const [addingImage, setAddingImage] = useState(false);
  const [uploadingFile, setUploadingFile] = useState(false);

  const [variantForm, setVariantForm] = useState(emptyVariant);
  const [addingVariant, setAddingVariant] = useState(false);

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  async function load() {
    setLoading(true);
    setError('');
    try {
      const [productRes, categoriesRes] = await Promise.all([
        fetchProductById(id),
        fetchCategories(),
      ]);
      setProduct(productRes.data);
      setCategories(categoriesRes.data);
      setForm({
        name: productRes.data.name,
        slug: productRes.data.slug,
        description: productRes.data.description ?? '',
        price: productRes.data.price,
        discountedPrice: productRes.data.discountedPrice ?? '',
        categoryId: productRes.data.categoryId,
        brand: productRes.data.brand ?? '',
        material: productRes.data.material ?? '',
        color: productRes.data.color ?? '',
        colorHex: productRes.data.colorHex ?? '',
        dimensions: productRes.data.dimensions ?? '',
        weight: productRes.data.weight ?? '',
        active: productRes.data.active,
        featured: productRes.data.featured,
      });
    } catch (err) {
      setError('دریافت اطلاعات محصول با خطا مواجه شد.');
    } finally {
      setLoading(false);
    }
  }

  function set(field) {
    return (e) => setForm((f) => ({ ...f, [field]: e.target.value }));
  }

  async function handleSaveDetails(e) {
    e.preventDefault();
    setError('');
    setInfo('');
    setSavingDetails(true);
    try {
      await updateProduct(id, {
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
      setInfo('تغییرات ذخیره شد.');
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'ذخیره تغییرات با خطا مواجه شد.');
    } finally {
      setSavingDetails(false);
    }
  }

  // Shared by both the URL form and the file upload button below -
  // either way, the end result is one more ProductImage row pointing
  // at some imageUrl (either pasted directly, or returned by /uploads).
  async function attachImage(url) {
    await addProductImage(id, {
      imageUrl: url,
      displayOrder: product.images.length,
      mainImage: product.images.length === 0,
    });
    load();
  }

  async function handleAddImage(e) {
    e.preventDefault();
    if (!imageUrl.trim()) return;
    setError('');
    setAddingImage(true);
    try {
      await attachImage(imageUrl.trim());
      setImageUrl('');
    } catch (err) {
      setError(err.response?.data?.message || 'افزودن تصویر با خطا مواجه شد.');
    } finally {
      setAddingImage(false);
    }
  }

  async function handleFileSelected(e) {
    const file = e.target.files?.[0];
    // Let the admin pick the same file again later (e.g. after an
    // error) without the input silently ignoring it.
    e.target.value = '';
    if (!file) return;

    setError('');
    setUploadingFile(true);
    try {
      const uploadRes = await uploadImage(file);
      await attachImage(uploadRes.data.url);
    } catch (err) {
      setError(err.response?.data?.message || 'آپلود تصویر با خطا مواجه شد.');
    } finally {
      setUploadingFile(false);
    }
  }

  async function handleDeleteImage(imageId) {
    setError('');
    try {
      await deleteProductImage(imageId);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'حذف تصویر با خطا مواجه شد.');
    }
  }

  async function handleAddVariant(e) {
    e.preventDefault();
    setError('');
    if (!variantForm.sku.trim() || variantForm.stock === '') {
      setError('SKU و موجودی برای تنوع الزامی هستن.');
      return;
    }
    setAddingVariant(true);
    try {
      await addProductVariant(id, {
        sku: variantForm.sku.trim(),
        color: variantForm.color || undefined,
        colorHex: variantForm.colorHex || undefined,
        size: variantForm.size || undefined,
        additionalPrice: variantForm.additionalPrice ? Number(variantForm.additionalPrice) : undefined,
        stock: Number(variantForm.stock),
        active: true,
      });
      setVariantForm(emptyVariant);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'افزودن تنوع با خطا مواجه شد.');
    } finally {
      setAddingVariant(false);
    }
  }

  async function handleUpdateVariantStock(variant, newStock) {
    setError('');
    try {
      await updateProductVariant(variant.id, {
        sku: variant.sku,
        color: variant.color,
        colorHex: variant.colorHex,
        size: variant.size,
        additionalPrice: variant.additionalPrice,
        stock: newStock,
        active: variant.active,
      });
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'به‌روزرسانی موجودی با خطا مواجه شد.');
    }
  }

  async function handleDeleteVariant(variantId) {
    setError('');
    try {
      await deleteProductVariant(variantId);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'حذف تنوع با خطا مواجه شد.');
    }
  }

  if (loading) {
    return <p className="mx-auto max-w-4xl px-4 py-8 text-gray-500">در حال بارگذاری...</p>;
  }

  if (!product || !form) {
    return (
      <p className="mx-auto max-w-4xl px-4 py-8 text-red-700">
        {error || 'محصول پیدا نشد.'}
      </p>
    );
  }

  const totalStock = product.variants.reduce((sum, v) => sum + (v.stock ?? 0), 0);

  return (
    <div className="mx-auto max-w-4xl px-4 py-8">
      <h1 className="mb-1 text-xl font-semibold">پنل مدیریت</h1>
      <AdminNav />

      <div className="mb-4 flex items-center justify-between">
        <h2 className="text-lg font-medium">ویرایش: {product.name}</h2>
        <Link to="/admin/products" className="text-sm text-gray-500 underline">
          بازگشت به لیست محصولات
        </Link>
      </div>

      {error && (
        <p className="mb-4 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
      )}
      {info && (
        <p className="mb-4 rounded bg-green-50 p-2 text-sm text-green-700">{info}</p>
      )}

      {totalStock === 0 && (
        <p className="mb-4 rounded bg-yellow-50 p-3 text-sm text-yellow-800">
          این محصول هنوز هیچ تنوعی با موجودی مثبت نداره — تا وقتی حداقل یک تنوع
          (پایین همین صفحه) اضافه نکنی، مشتری‌ها نمی‌تونن اون رو به سبد خرید اضافه کنن.
        </p>
      )}

      {/* اطلاعات پایه */}
      <form onSubmit={handleSaveDetails} className="mb-8 grid gap-3 rounded border bg-white p-4 sm:grid-cols-2">
        <div className="sm:col-span-2">
          <label className="mb-1 block text-sm font-medium">نام محصول *</label>
          <input required value={form.name} onChange={set('name')} className="w-full rounded border px-3 py-2" />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">اسلاگ (slug) *</label>
          <input required value={form.slug} onChange={set('slug')} className="w-full rounded border px-3 py-2" />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">دسته‌بندی *</label>
          <select required value={form.categoryId} onChange={set('categoryId')} className="w-full rounded border px-3 py-2">
            {categories.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name}
              </option>
            ))}
          </select>
        </div>

        <div className="sm:col-span-2">
          <label className="mb-1 block text-sm font-medium">توضیحات</label>
          <textarea value={form.description} onChange={set('description')} rows={3} className="w-full rounded border px-3 py-2" />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">قیمت (تومان) *</label>
          <input required type="number" min={0} value={form.price} onChange={set('price')} className="w-full rounded border px-3 py-2" />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">قیمت با تخفیف</label>
          <input type="number" min={0} value={form.discountedPrice} onChange={set('discountedPrice')} className="w-full rounded border px-3 py-2" />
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
          <input value={form.dimensions} onChange={set('dimensions')} className="w-full rounded border px-3 py-2" />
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
          <button type="submit" disabled={savingDetails} className="rounded bg-gray-900 px-4 py-2 text-white disabled:opacity-50">
            {savingDetails ? 'در حال ذخیره...' : 'ذخیره تغییرات'}
          </button>
        </div>
      </form>

      {/* تصاویر */}
      <section className="mb-8">
        <h3 className="mb-3 text-base font-medium">تصاویر</h3>

        {product.images.length > 0 && (
          <div className="mb-3 flex flex-wrap gap-3">
            {product.images.map((img) => (
              <div key={img.id} className="relative h-24 w-24 overflow-hidden rounded border">
                <img src={resolveImageUrl(img.imageUrl)} alt="" className="h-full w-full object-cover" />
                {img.mainImage && (
                  <span className="absolute bottom-0 right-0 bg-gray-900/80 px-1 text-[10px] text-white">
                    اصلی
                  </span>
                )}
                <button
                  onClick={() => handleDeleteImage(img.id)}
                  className="absolute left-0 top-0 bg-red-600/90 px-1.5 text-xs text-white"
                >
                  ✕
                </button>
              </div>
            ))}
          </div>
        )}

        <div className="mb-3 flex items-center gap-3">
          <label className="cursor-pointer rounded border bg-white px-4 py-2 text-sm hover:bg-gray-50">
            {uploadingFile ? 'در حال آپلود...' : '📁 آپلود عکس از کامپیوتر'}
            <input
              type="file"
              accept="image/jpeg,image/png,image/webp,image/gif"
              onChange={handleFileSelected}
              disabled={uploadingFile}
              className="hidden"
            />
          </label>
          <span className="text-xs text-gray-400">حداکثر ۵ مگابایت</span>
        </div>

        <form onSubmit={handleAddImage} className="flex gap-2">
          <input
            value={imageUrl}
            onChange={(e) => setImageUrl(e.target.value)}
            placeholder="یا آدرس تصویر (URL) رو اینجا بچسبون"
            className="flex-1 rounded border px-3 py-2"
          />
          <button
            type="submit"
            disabled={addingImage}
            className="rounded bg-gray-900 px-4 py-2 text-sm text-white disabled:opacity-50"
          >
            افزودن
          </button>
        </form>
        <p className="mt-1 text-xs text-gray-500">
          می‌تونی مستقیم عکس از کامپیوترت آپلود کنی، یا اگه عکس رو جای دیگه‌ای (مثلاً imgur) گذاشتی، لینکش رو بچسبون.
        </p>
      </section>

      {/* تنوع‌ها (رنگ/سایز/موجودی) */}
      <section>
        <h3 className="mb-3 text-base font-medium">تنوع‌ها و موجودی</h3>

        {product.variants.length > 0 && (
          <div className="mb-3 divide-y rounded border bg-white">
            {product.variants.map((v) => (
              <div key={v.id} className="flex items-center gap-4 p-3">
                {v.color && (
                  <span
                    className="h-5 w-5 shrink-0 rounded-full border border-gray-300"
                    style={{ backgroundColor: v.colorHex || colorToHex(v.color) }}
                    title={v.color}
                  />
                )}
                <div className="flex-1">
                  <p className="text-sm font-medium">{v.sku}</p>
                  <p className="text-xs text-gray-500">
                    {[v.color, v.size].filter(Boolean).join(' / ') || '—'}
                    {v.additionalPrice ? ` · +${formatPrice(v.additionalPrice)}` : ''}
                  </p>
                </div>
                <input
                  type="number"
                  min={0}
                  defaultValue={v.stock}
                  onBlur={(e) => {
                    const newStock = Number(e.target.value);
                    if (newStock !== v.stock) handleUpdateVariantStock(v, newStock);
                  }}
                  className="w-20 rounded border px-2 py-1 text-sm"
                  title="موجودی"
                />
                <button
                  onClick={() => handleDeleteVariant(v.id)}
                  className="text-sm text-red-600 underline"
                >
                  حذف
                </button>
              </div>
            ))}
          </div>
        )}

        <form onSubmit={handleAddVariant} className="grid grid-cols-2 gap-2 rounded border bg-white p-3 sm:grid-cols-5">
          <input
            value={variantForm.sku}
            onChange={(e) => setVariantForm((f) => ({ ...f, sku: e.target.value }))}
            placeholder="SKU *"
            className="rounded border px-2 py-1.5 text-sm"
          />
          <div className="flex items-center gap-1">
            <input
              value={variantForm.color}
              onChange={(e) => {
                const color = e.target.value;
                setVariantForm((f) => ({
                  ...f,
                  color,
                  // تا وقتی ادمین خودش رنگی انتخاب نکرده، از روی نام حدس بزن
                  colorHex: f.colorHex || normalizeHex(colorToHex(color)) || '',
                }));
              }}
              placeholder="رنگ"
              className="w-full min-w-0 rounded border px-2 py-1.5 text-sm"
            />
            <input
              type="color"
              value={normalizeHex(variantForm.colorHex) || '#8a8580'}
              onChange={(e) => setVariantForm((f) => ({ ...f, colorHex: e.target.value }))}
              title="انتخاب رنگ"
              aria-label="انتخاب کد رنگ تنوع"
              className="h-8 w-9 shrink-0 cursor-pointer rounded border bg-white p-0.5"
            />
          </div>
          <input
            value={variantForm.size}
            onChange={(e) => setVariantForm((f) => ({ ...f, size: e.target.value }))}
            placeholder="سایز"
            className="rounded border px-2 py-1.5 text-sm"
          />
          <input
            type="number"
            min={0}
            value={variantForm.stock}
            onChange={(e) => setVariantForm((f) => ({ ...f, stock: e.target.value }))}
            placeholder="موجودی *"
            className="rounded border px-2 py-1.5 text-sm"
          />
          <button
            type="submit"
            disabled={addingVariant}
            className="rounded bg-gray-900 px-3 py-1.5 text-sm text-white disabled:opacity-50"
          >
            افزودن تنوع
          </button>
        </form>
      </section>
    </div>
  );
}
