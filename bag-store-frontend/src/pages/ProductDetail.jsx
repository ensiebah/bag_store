import { useEffect, useMemo, useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import Seo, { productJsonLd } from '../components/Seo.jsx';
import { fetchProductById } from '../api/productApi';
import { useAuth } from '../context/AuthContext.jsx';
import { useCart } from '../context/CartContext.jsx';
import { resolveImageUrl, formatPrice } from '../utils/format';
import { colorToHex } from '../utils/colors';
import ProductReviews from '../components/ProductReviews.jsx';

function localFormatPrice(value) {
  if (value === null || value === undefined) return '';
  try {
    return formatPrice(value);
  } catch {
    return new Intl.NumberFormat('fa-IR').format(value) + ' تومان';
  }
}

export default function ProductDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const { addItem } = useCart();

  const [product, setProduct] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedImageIdx, setSelectedImageIdx] = useState(0);
  const [selectedColor, setSelectedColor] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [adding, setAdding] = useState(false);
  const [addError, setAddError] = useState('');
  const [addedMessage, setAddedMessage] = useState('');
  const [activeTab, setActiveTab] = useState('description'); // description | specs | reviews

  useEffect(() => {
    setLoading(true);
    setError('');
    setSelectedImageIdx(0);
    fetchProductById(id)
      .then((res) => {
        const p = res.data;
        setProduct(p);
        const active = (p.variants || []).filter((v) => v.active);
        // رنگ‌های یکتا از واریانت‌ها (بدون سایز)
        const colors = [...new Set(active.map((v) => v.color).filter(Boolean))];
        if (colors.length) {
          setSelectedColor(colors[0]);
        } else if (p.color) {
          setSelectedColor(p.color);
        } else {
          setSelectedColor(null);
        }
      })
      .catch(() => setError('محصول پیدا نشد یا در دریافت آن خطایی رخ داد.'))
      .finally(() => setLoading(false));
  }, [id]);

  const activeVariants = useMemo(
    () => (product?.variants || []).filter((v) => v.active),
    [product]
  );

  /** رنگ‌های موجود این محصول فقط */
  const availableColors = useMemo(() => {
    const fromVariants = [
      ...new Set(activeVariants.map((v) => v.color).filter(Boolean)),
    ];
    if (fromVariants.length) return fromVariants;
    if (product?.color) return [product.color];
    return [];
  }, [activeVariants, product]);

  /** واریانت انتخاب‌شده بر اساس رنگ (اولین موجود از آن رنگ) */
  const selectedVariant = useMemo(() => {
    if (!activeVariants.length) return null;
    if (selectedColor) {
      const match = activeVariants.find(
        (v) => v.color === selectedColor && (v.stock == null || v.stock > 0)
      );
      if (match) return match;
      return activeVariants.find((v) => v.color === selectedColor) || activeVariants[0];
    }
    return activeVariants.find((v) => v.stock == null || v.stock > 0) || activeVariants[0];
  }, [activeVariants, selectedColor]);

  async function handleAddToCart() {
    setAddError('');
    setAddedMessage('');

    if (!isAuthenticated) {
      navigate('/login', { state: { from: { pathname: `/products/${id}` } } });
      return;
    }

    if (!selectedVariant?.id) {
      setAddError('این محصول در حال حاضر موجود نیست.');
      return;
    }

    if (selectedVariant.stock != null && selectedVariant.stock <= 0) {
      setAddError('رنگ انتخاب‌شده ناموجود است.');
      return;
    }

    setAdding(true);
    try {
      await addItem(selectedVariant.id, quantity);
      setAddedMessage('به سبد خرید اضافه شد.');
    } catch (err) {
      setAddError(
        err.response?.data?.message || 'افزودن به سبد خرید با خطا مواجه شد.'
      );
    } finally {
      setAdding(false);
    }
  }

  if (loading) {
    return (
      <div className="flex justify-center py-24" role="status">
        <div className="h-8 w-8 animate-spin rounded-full border-2 border-[#a67c52] border-t-transparent" />
      </div>
    );
  }

  if (error || !product) {
    return (
      <div className="mx-auto max-w-3xl px-4 py-16 text-center">
        <p className="text-red-700">{error || 'محصول پیدا نشد.'}</p>
        <Link to="/shop" className="mt-4 inline-block text-sm text-[#a67c52] hover:underline">
          بازگشت به فروشگاه
        </Link>
      </div>
    );
  }

  const images = product.images?.length ? product.images : [];
  const hasDiscount =
    product.discountedPrice != null && product.discountedPrice < product.price;
  const mainImageUrl = images[selectedImageIdx]
    ? resolveImageUrl(images[selectedImageIdx].imageUrl)
    : images[0]
      ? resolveImageUrl(images[0].imageUrl)
      : undefined;
  const displayPrice = hasDiscount ? product.discountedPrice : product.price;
  const desc = (product.description || product.name || '').slice(0, 155);
  const rating = product.averageRating ?? 0;
  const reviewCount = product.reviewCount ?? 0;

  const tabs = [
    { id: 'description', label: 'توضیحات' },
    { id: 'specs', label: 'مشخصات' },
    { id: 'reviews', label: 'نظرات کاربران' },
  ];

  return (
    <div className="mx-auto max-w-6xl px-4 py-10 md:px-6 md:py-14">
      <Seo
        title={product.name}
        description={desc}
        path={`/products/${product.id}`}
        image={mainImageUrl}
        type="product"
        jsonLd={productJsonLd(product, displayPrice, mainImageUrl)}
      />

      <nav className="mb-8 text-sm text-stone-400" aria-label="مسیر صفحه">
        <Link to="/" className="hover:text-stone-700">
          صفحه اصلی
        </Link>
        <span className="mx-2">/</span>
        <Link to="/shop" className="hover:text-stone-700">
          فروشگاه
        </Link>
        <span className="mx-2">/</span>
        <span className="text-stone-700 line-clamp-1">{product.name}</span>
      </nav>

      <div className="grid gap-10 lg:grid-cols-2 lg:gap-14">
        {/* Gallery */}
        <div>
          <div className="aspect-[4/5] w-full overflow-hidden rounded-2xl bg-[#ebe3d6]/40">
            {images[selectedImageIdx] || images[0] ? (
              <img
                src={resolveImageUrl(
                  (images[selectedImageIdx] || images[0]).imageUrl
                )}
                alt={product.name}
                className="h-full w-full object-cover"
              />
            ) : (
              <div className="flex h-full items-center justify-center text-stone-400">
                بدون تصویر
              </div>
            )}
          </div>
          {images.length > 1 && (
            <div className="mt-3 flex gap-2 overflow-x-auto pb-1">
              {images.map((img, idx) => (
                <button
                  key={img.id || idx}
                  type="button"
                  onClick={() => setSelectedImageIdx(idx)}
                  className={`h-16 w-16 shrink-0 overflow-hidden rounded-xl border-2 transition ${
                    selectedImageIdx === idx
                      ? 'border-[#2a231c]'
                      : 'border-transparent opacity-70 hover:opacity-100'
                  }`}
                >
                  <img
                    src={resolveImageUrl(img.imageUrl)}
                    alt=""
                    className="h-full w-full object-cover"
                  />
                </button>
              ))}
            </div>
          )}
        </div>

        {/* Info */}
        <div className="flex flex-col">
          {/* نام بزرگ + برند */}
          <h1 className="text-2xl font-semibold leading-snug tracking-tight text-[#2a231c] md:text-3xl lg:text-4xl">
            {product.name}
          </h1>
          {product.brand && (
            <p className="mt-2 text-base text-stone-500 md:text-lg">{product.brand}</p>
          )}

          {/* ستاره و تعداد نظر زیر اسم */}
          <div className="mt-3 flex items-center gap-2 text-sm">
            <div className="flex items-center gap-0.5" aria-label={`امتیاز ${rating}`}>
              {[1, 2, 3, 4, 5].map((n) => (
                <span
                  key={n}
                  className="text-base"
                  style={{ color: n <= Math.round(rating) ? '#c4a574' : '#e7e0d4' }}
                >
                  ★
                </span>
              ))}
            </div>
            {reviewCount > 0 ? (
              <button
                type="button"
                onClick={() => setActiveTab('reviews')}
                className="text-stone-500 transition hover:text-stone-800"
              >
                {rating ? rating.toFixed(1) : ''} ({new Intl.NumberFormat('fa-IR').format(reviewCount)} نظر)
              </button>
            ) : (
              <span className="text-stone-400">هنوز نظری ثبت نشده</span>
            )}
          </div>

          {/* قیمت */}
          <div className="mt-5 flex items-baseline gap-3">
            {hasDiscount ? (
              <>
                <span className="text-2xl font-semibold text-[#2a231c]">
                  {localFormatPrice(product.discountedPrice)}
                </span>
                <span className="text-base text-stone-400 line-through">
                  {localFormatPrice(product.price)}
                </span>
              </>
            ) : (
              <span className="text-2xl font-semibold text-[#2a231c]">
                {localFormatPrice(product.price)}
              </span>
            )}
          </div>

          {/* پالت رنگ — فقط رنگ‌های موجود این محصول */}
          {availableColors.length > 0 && (
            <div className="mt-8">
              <p className="mb-3 text-sm font-medium text-stone-700">
                رنگ
                {selectedColor && (
                  <span className="mr-2 font-normal text-stone-500">— {selectedColor}</span>
                )}
              </p>
              <div className="flex flex-wrap gap-3" role="listbox" aria-label="انتخاب رنگ">
                {availableColors.map((colorName) => {
                  const variantForColor = activeVariants.find((v) => v.color === colorName);
                  // هر رنگ کد رنگ خودش را از واریانت می‌گیرد (یک محصول
                  // می‌تواند چند رنگ داشته باشد). اگر واریانت کد رنگ
                  // نداشت، رنگ خود محصول و بعد حدس از روی نام.
                  const hex =
                    variantForColor?.colorHex ||
                    (product.color === colorName && product.colorHex) ||
                    colorToHex(colorName);
                  const selected = selectedColor === colorName;
                  const outOfStock =
                    variantForColor &&
                    variantForColor.stock != null &&
                    variantForColor.stock <= 0;
                  const isLight =
                    ['#f7f7f5', '#f0e6d3', '#d4c4a8', '#c0c0c0', '#c9a227'].includes(hex) ||
                    hex.toLowerCase().startsWith('#f') ||
                    hex.toLowerCase().startsWith('#e') ||
                    hex.toLowerCase().startsWith('#d');

                  return (
                    <button
                      key={colorName}
                      type="button"
                      role="option"
                      aria-selected={selected}
                      aria-label={colorName}
                      title={colorName}
                      disabled={outOfStock}
                      onClick={() => setSelectedColor(colorName)}
                      className={`relative h-10 w-10 rounded-full border transition ${
                        selected
                          ? 'scale-105 ring-2 ring-[#2a231c] ring-offset-2 ring-offset-[#faf6f0]'
                          : 'border-stone-200/80 hover:scale-105'
                      } ${outOfStock ? 'cursor-not-allowed opacity-40' : ''}`}
                      style={{ backgroundColor: hex }}
                    >
                      {selected && (
                        <span
                          className="absolute inset-0 flex items-center justify-center"
                          style={{ color: isLight ? '#2a231c' : '#fff' }}
                        >
                          <svg width="14" height="14" viewBox="0 0 12 12" fill="none">
                            <path
                              d="M2 6l3 3 5-5"
                              stroke="currentColor"
                              strokeWidth="1.6"
                              strokeLinecap="round"
                              strokeLinejoin="round"
                            />
                          </svg>
                        </span>
                      )}
                    </button>
                  );
                })}
              </div>
            </div>
          )}

          {/* تعداد */}
          <div className="mt-6 flex items-center gap-3">
            <span className="text-sm font-medium text-stone-700">تعداد</span>
            <div className="inline-flex items-center rounded-full border border-stone-200 bg-white">
              <button
                type="button"
                aria-label="کاهش"
                onClick={() => setQuantity((q) => Math.max(1, q - 1))}
                className="flex h-10 w-10 items-center justify-center text-stone-600 transition hover:bg-stone-50"
              >
                −
              </button>
              <span className="min-w-[2.5rem] text-center text-sm font-medium">
                {new Intl.NumberFormat('fa-IR').format(quantity)}
              </span>
              <button
                type="button"
                aria-label="افزایش"
                onClick={() => setQuantity((q) => q + 1)}
                className="flex h-10 w-10 items-center justify-center text-stone-600 transition hover:bg-stone-50"
              >
                +
              </button>
            </div>
          </div>

          {selectedVariant?.stock != null &&
            selectedVariant.stock > 0 &&
            selectedVariant.stock <= 3 && (
              <p className="mt-3 text-xs font-medium text-amber-800">
                تنها {new Intl.NumberFormat('fa-IR').format(selectedVariant.stock)} عدد از این رنگ باقی مانده
              </p>
            )}

          {addError && (
            <p className="mt-4 rounded-xl bg-red-50 px-3 py-2 text-sm text-red-700">{addError}</p>
          )}
          {addedMessage && (
            <p className="mt-4 rounded-xl bg-emerald-50 px-3 py-2 text-sm text-emerald-800">
              {addedMessage}
            </p>
          )}

          {/* افزودن به سبد */}
          <button
            type="button"
            onClick={handleAddToCart}
            disabled={adding || !selectedVariant}
            className="mt-6 w-full rounded-full bg-[#2a231c] py-3.5 text-sm font-medium text-[#faf6f0] transition hover:bg-[#3d3429] disabled:opacity-50"
          >
            {adding ? 'در حال افزودن...' : 'افزودن به سبد خرید'}
          </button>
        </div>
      </div>

      {/* تب‌ها: توضیحات / مشخصات / نظرات */}
      <div className="mt-14 border-t border-stone-200/80 pt-8">
        <div
          className="flex gap-1 overflow-x-auto border-b border-stone-200/80"
          role="tablist"
          aria-label="جزئیات محصول"
        >
          {tabs.map((tab) => (
            <button
              key={tab.id}
              type="button"
              role="tab"
              aria-selected={activeTab === tab.id}
              onClick={() => setActiveTab(tab.id)}
              className={`shrink-0 border-b-2 px-5 py-3 text-sm font-medium transition ${
                activeTab === tab.id
                  ? 'border-[#2a231c] text-[#2a231c]'
                  : 'border-transparent text-stone-500 hover:text-stone-800'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>

        <div className="py-8" role="tabpanel">
          {activeTab === 'description' && (
            <div className="max-w-3xl text-sm leading-8 text-stone-600">
              {product.description ? (
                <p className="whitespace-pre-line">{product.description}</p>
              ) : (
                <p className="text-stone-400">توضیحی برای این محصول ثبت نشده است.</p>
              )}
            </div>
          )}

          {activeTab === 'specs' && (
            <dl className="grid max-w-xl gap-4 text-sm sm:grid-cols-2">
              {product.brand && (
                <div className="rounded-xl border border-stone-200/80 bg-white/60 px-4 py-3">
                  <dt className="text-xs text-stone-400">برند</dt>
                  <dd className="mt-1 font-medium text-stone-800">{product.brand}</dd>
                </div>
              )}
              {product.material && (
                <div className="rounded-xl border border-stone-200/80 bg-white/60 px-4 py-3">
                  <dt className="text-xs text-stone-400">جنس</dt>
                  <dd className="mt-1 font-medium text-stone-800">{product.material}</dd>
                </div>
              )}
              {availableColors.length > 0 && (
                <div className="rounded-xl border border-stone-200/80 bg-white/60 px-4 py-3">
                  <dt className="text-xs text-stone-400">رنگ‌های موجود</dt>
                  <dd className="mt-1 font-medium text-stone-800">
                    {availableColors.join('، ')}
                  </dd>
                </div>
              )}
              {product.dimensions && (
                <div className="rounded-xl border border-stone-200/80 bg-white/60 px-4 py-3">
                  <dt className="text-xs text-stone-400">ابعاد</dt>
                  <dd className="mt-1 font-medium text-stone-800">{product.dimensions}</dd>
                </div>
              )}
              {!product.brand &&
                !product.material &&
                !availableColors.length &&
                !product.dimensions && (
                  <p className="text-stone-400 sm:col-span-2">مشخصات تکمیلی ثبت نشده است.</p>
                )}
            </dl>
          )}

          {activeTab === 'reviews' && (
            <div className="max-w-3xl">
              <ProductReviews productId={Number(id)} />
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
