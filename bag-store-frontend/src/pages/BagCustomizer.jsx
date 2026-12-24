import { useEffect, useMemo, useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import Seo from '../components/Seo.jsx';
import { fetchCustomizationModel } from '../api/customizationApi';
import { useCart } from '../context/CartContext.jsx';
import { useAuth } from '../context/AuthContext.jsx';
import { resolveImageUrl, formatPrice } from '../utils/format';
import { colorToHex } from '../utils/colors';

/**
 * صفحه‌ی سفارشی‌سازی کیف. پیش‌نمایش با روش لایه‌ای ساخته می‌شود: یک
 * تصویر پایه (baseImageUrl مدل) و روی آن، برای هر گزینه یک تصویر
 * لایه (layerImageUrl مقدار انتخاب‌شده)، چیده‌شده بر اساس displayOrder
 * گزینه‌ها. یعنی برای نمایش یک ترکیب جدید، فقط یک <img> عوض می‌شود -
 * نه اینکه یک عکس کامل جداگانه برای هر ترکیب ممکن لازم باشد.
 */
export default function BagCustomizer() {
  const { slug } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const { addCustomizedItem } = useCart();

  const [model, setModel] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // optionId -> valueId
  const [selections, setSelections] = useState({});

  const [quantity, setQuantity] = useState(1);
  const [adding, setAdding] = useState(false);
  const [addError, setAddError] = useState('');
  const [addedMessage, setAddedMessage] = useState('');

  useEffect(() => {
    setLoading(true);
    setError('');
    fetchCustomizationModel(slug)
      .then((res) => {
        setModel(res.data);
        // پیش‌فرض: اولین مقدار فعال هر گزینه انتخاب می‌شود تا از همان
        // اول یک پیش‌نمایش و قیمت کامل نمایش داده شود.
        const defaults = {};
        (res.data.options || []).forEach((opt) => {
          if (opt.values?.length > 0) {
            defaults[opt.id] = opt.values[0].id;
          }
        });
        setSelections(defaults);
      })
      .catch(() => setError('این مدل کیف پیدا نشد یا دیگر قابل‌سفارشی‌سازی نیست.'))
      .finally(() => setLoading(false));
  }, [slug]);

  const sortedOptions = useMemo(
    () => [...(model?.options || [])].sort((a, b) => a.displayOrder - b.displayOrder),
    [model]
  );

  // برای هر گزینه، خودِ آبجکت مقدارِ انتخاب‌شده (نه فقط آی‌دی‌اش) -
  // هم برای پیش‌نمایش لایه‌ها لازم است هم برای محاسبه‌ی قیمت.
  const selectedValueByOption = useMemo(() => {
    const map = {};
    sortedOptions.forEach((opt) => {
      const valueId = selections[opt.id];
      map[opt.id] = opt.values.find((v) => v.id === valueId) || null;
    });
    return map;
  }, [sortedOptions, selections]);

  const totalPrice = useMemo(() => {
    if (!model) return 0;
    let total = Number(model.basePrice) || 0;
    Object.values(selectedValueByOption).forEach((value) => {
      if (value) total += Number(value.additionalPrice) || 0;
    });
    return total;
  }, [model, selectedValueByOption]);

  const allOptionsSelected = sortedOptions.every(
    (opt) => opt.values.length === 0 || selectedValueByOption[opt.id]
  );

  function selectValue(optionId, valueId) {
    setSelections((prev) => ({ ...prev, [optionId]: valueId }));
    setAddedMessage('');
  }

  async function handleAddToCart() {
    setAddError('');
    setAddedMessage('');

    if (!isAuthenticated) {
      navigate('/login', { state: { from: { pathname: `/customize/${slug}` } } });
      return;
    }

    if (!allOptionsSelected) {
      setAddError('لطفاً برای همه‌ی گزینه‌ها یک انتخاب انجام دهید.');
      return;
    }

    const optionValueIds = Object.values(selectedValueByOption)
      .filter(Boolean)
      .map((v) => v.id);

    setAdding(true);
    try {
      await addCustomizedItem(model.id, optionValueIds, quantity);
      setAddedMessage('کیف سفارشی‌شده‌ی شما به سبد خرید اضافه شد.');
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
      <div className="flex justify-center py-24">
        <div className="h-8 w-8 animate-spin rounded-full border-2 border-[#a67c52] border-t-transparent" />
      </div>
    );
  }

  if (error || !model) {
    return (
      <div className="mx-auto max-w-2xl px-4 py-16 text-center">
        <p className="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">
          {error}
        </p>
        <Link to="/customize" className="mt-4 inline-block text-sm text-[#a67c52] hover:underline">
          ← بازگشت به مدل‌های قابل‌سفارشی‌سازی
        </Link>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-6xl px-4 py-10 sm:px-6">
      <Seo title={`سفارشی‌سازی ${model.name}`} path={`/customize/${model.slug}`} noindex />

      <nav className="mb-6 text-sm text-stone-400" aria-label="مسیر صفحه">
        <Link to="/" className="hover:text-stone-700">صفحه اصلی</Link>
        <span className="mx-2">/</span>
        <Link to="/customize" className="hover:text-stone-700">سفارشی‌سازی کیف</Link>
        <span className="mx-2">/</span>
        <span className="text-stone-700">{model.name}</span>
      </nav>

      <div className="grid gap-10 md:grid-cols-2">
        {/* پیش‌نمایش لایه‌ای */}
        <div className="relative aspect-square w-full overflow-hidden rounded-2xl border border-stone-200/70 bg-[#f5efe6]">
          {model.baseImageUrl && (
            <img
              src={resolveImageUrl(model.baseImageUrl)}
              alt={model.name}
              className="absolute inset-0 h-full w-full object-contain p-6"
              style={{ zIndex: 0 }}
            />
          )}
          {sortedOptions.map((opt) => {
            const value = selectedValueByOption[opt.id];
            if (!value?.layerImageUrl) return null;
            return (
              <img
                key={opt.id}
                src={resolveImageUrl(value.layerImageUrl)}
                alt={`${opt.name}: ${value.name}`}
                className="absolute inset-0 h-full w-full object-contain p-6 transition-opacity duration-200"
                style={{ zIndex: opt.displayOrder + 1 }}
              />
            );
          })}
        </div>

        {/* کنترل‌های سفارشی‌سازی */}
        <div>
          <h1 className="text-2xl font-semibold tracking-tight text-stone-900 md:text-3xl">
            {model.name}
          </h1>
          {model.description && (
            <p className="mt-2 text-sm leading-7 text-stone-600">{model.description}</p>
          )}

          <p className="mt-4 text-xl font-semibold text-stone-900">
            {formatPrice(totalPrice)}
          </p>

          <div className="mt-6 space-y-6">
            {sortedOptions.map((opt) => (
              <div key={opt.id}>
                <p className="mb-2 text-sm font-medium text-stone-800">{opt.name}</p>

                {opt.type === 'COLOR' ? (
                  <div className="flex flex-wrap gap-2">
                    {opt.values.map((value) => {
                      const selected = selectedValueByOption[opt.id]?.id === value.id;
                      const hex = value.colorHex || colorToHex(value.name);
                      return (
                        <button
                          key={value.id}
                          type="button"
                          onClick={() => selectValue(opt.id, value.id)}
                          title={
                            value.additionalPrice > 0
                              ? `${value.name} (+${formatPrice(value.additionalPrice)})`
                              : value.name
                          }
                          aria-label={value.name}
                          aria-pressed={selected}
                          className={`h-8 w-8 rounded-full border-2 transition ${
                            selected
                              ? 'border-stone-900 ring-2 ring-stone-900/20'
                              : 'border-stone-300 hover:border-stone-500'
                          }`}
                          style={{ backgroundColor: hex }}
                        />
                      );
                    })}
                  </div>
                ) : (
                  <div className="flex flex-wrap gap-2">
                    {opt.values.map((value) => {
                      const selected = selectedValueByOption[opt.id]?.id === value.id;
                      return (
                        <button
                          key={value.id}
                          type="button"
                          onClick={() => selectValue(opt.id, value.id)}
                          aria-pressed={selected}
                          className={`rounded-full border px-3.5 py-1.5 text-xs font-medium transition ${
                            selected
                              ? 'border-stone-900 bg-stone-900 text-white'
                              : 'border-stone-300 text-stone-700 hover:border-stone-500'
                          }`}
                        >
                          {value.name}
                          {value.additionalPrice > 0 && (
                            <span className="mr-1 opacity-70">
                              (+{formatPrice(value.additionalPrice)})
                            </span>
                          )}
                        </button>
                      );
                    })}
                  </div>
                )}
              </div>
            ))}
          </div>

          {/* تعداد */}
          <div className="mt-6 flex items-center gap-3">
            <span className="text-sm text-stone-600">تعداد:</span>
            <div className="flex items-center gap-3 rounded-full border border-stone-200 px-3 py-1.5">
              <button
                type="button"
                onClick={() => setQuantity((q) => Math.max(1, q - 1))}
                disabled={quantity <= 1}
                className="text-stone-500 disabled:opacity-30"
                aria-label="کاهش تعداد"
              >
                −
              </button>
              <span className="w-5 text-center text-sm tabular-nums">{quantity}</span>
              <button
                type="button"
                onClick={() => setQuantity((q) => q + 1)}
                className="text-stone-500"
                aria-label="افزایش تعداد"
              >
                +
              </button>
            </div>
          </div>

          {addError && (
            <p className="mt-4 rounded-xl bg-red-50 p-3 text-sm text-red-700">{addError}</p>
          )}
          {addedMessage && (
            <p className="mt-4 rounded-xl border border-[#c4a574]/25 bg-[#faf7f2] p-3 text-sm text-stone-700">
              {addedMessage}{' '}
              <Link to="/cart" className="font-medium text-[#a67c52] hover:underline">
                مشاهده سبد خرید
              </Link>
            </p>
          )}

          <button
            type="button"
            onClick={handleAddToCart}
            disabled={adding || !allOptionsSelected}
            className="btn-primary mt-6 w-full disabled:cursor-not-allowed disabled:opacity-50"
          >
            {adding ? 'در حال افزودن...' : 'افزودن به سبد خرید'}
          </button>
        </div>
      </div>
    </div>
  );
}
