import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useCart } from '../context/CartContext.jsx';
import PendingOrdersBanner from '../components/PendingOrdersBanner.jsx';
import { formatPrice, resolveImageUrl } from '../utils/format';
import Seo from '../components/Seo.jsx';

export default function Cart() {
  const { cart, loading, updateItem, removeItem, clear } = useCart();
  const navigate = useNavigate();
  const [busyItemId, setBusyItemId] = useState(null);
  const [error, setError] = useState('');

  async function handleQuantityChange(itemId, quantity) {
    if (quantity < 1) return;
    setError('');
    setBusyItemId(itemId);
    try {
      await updateItem(itemId, quantity);
    } catch (err) {
      setError(err.response?.data?.message || 'به‌روزرسانی تعداد ناموفق بود.');
    } finally {
      setBusyItemId(null);
    }
  }

  async function handleRemove(itemId) {
    setError('');
    setBusyItemId(itemId);
    try {
      await removeItem(itemId);
    } catch (err) {
      setError(err.response?.data?.message || 'حذف آیتم ناموفق بود.');
    } finally {
      setBusyItemId(null);
    }
  }

  if (loading && !cart) {
    return (
      <div className="flex justify-center py-24">
        <div className="h-8 w-8 animate-spin rounded-full border-2 border-[#a67c52] border-t-transparent" />
      </div>
    );
  }

  const items = cart?.items ?? [];

  return (
    <div className="mx-auto max-w-6xl px-4 py-10 sm:px-6">
      <Seo title="سبد خرید" path="/cart" noindex />
      <h1 className="mb-6 text-2xl font-semibold text-stone-900">سبد خرید</h1>

      <PendingOrdersBanner />

      {error && (
        <p className="mb-4 rounded-xl bg-red-50 p-3 text-sm text-red-700">{error}</p>
      )}

      {items.length === 0 ? (
        <div className="flex flex-col items-center rounded-2xl border border-stone-200/80 bg-white px-6 py-16 text-center">
          <svg xmlns="http://www.w3.org/2000/svg" className="mb-4 h-12 w-12 text-stone-300" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.2} d="M3 3h2l.4 2M7 13h10l3-8H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m-10 0a2 2 0 104 0m6 0a2 2 0 104 0" />
          </svg>
          <p className="text-stone-500">سبد خرید شما خالی است.</p>
          <Link to="/shop" className="btn-primary mt-6 inline-flex">
            مشاهده محصولات
          </Link>
        </div>
      ) : (
        <div className="grid gap-6 lg:grid-cols-3">
          {/* آیتم‌ها */}
          <div className="space-y-3 lg:col-span-2">
            {items.map((item) => {
              const busy = busyItemId === item.id;
              return (
                <div
                  key={item.id}
                  className="flex flex-wrap items-center gap-3 rounded-2xl border border-stone-200/80 bg-white p-4 shadow-[0_2px_16px_rgba(28,25,23,0.03)] sm:flex-nowrap sm:gap-4"
                >
                  <Link
                    to={item.productId ? `/products/${item.productId}` : '#'}
                    className="h-20 w-20 shrink-0 overflow-hidden rounded-xl bg-stone-100"
                  >
                    {item.productImageUrl ? (
                      <img
                        src={resolveImageUrl(item.productImageUrl)}
                        alt={item.productName}
                        className="h-full w-full object-cover"
                      />
                    ) : null}
                  </Link>

                  <div className="min-w-0 flex-1">
                    <Link
                      to={item.productId ? `/products/${item.productId}` : '#'}
                      className="line-clamp-1 font-medium text-stone-900 hover:underline"
                    >
                      {item.productName}
                    </Link>
                    {(item.color || item.size) && (
                      <p className="mt-0.5 text-xs text-stone-400">
                        {[item.color, item.size].filter(Boolean).join(' / ')}
                      </p>
                    )}
                    <p className="mt-2 text-sm text-stone-500">{formatPrice(item.unitPrice)}</p>
                  </div>

                  {/* استپر تعداد + قیمت + حذف — روی موبایل به یه ردیف جدا
                      می‌رن تا اسم محصول فشرده نشه */}
                  <div className="flex w-full items-center justify-between gap-3 sm:w-auto sm:justify-end">
                    <div className="flex items-center gap-2 rounded-full border border-stone-200 px-1.5 py-1">
                      <button
                        onClick={() => handleQuantityChange(item.id, item.quantity - 1)}
                        disabled={busy || item.quantity <= 1}
                        className="flex h-6 w-6 items-center justify-center rounded-full text-stone-600 transition hover:bg-stone-100 disabled:opacity-30"
                        aria-label="کاهش تعداد"
                      >
                        −
                      </button>
                      <span className="w-5 text-center text-sm tabular-nums">{item.quantity}</span>
                      <button
                        onClick={() => handleQuantityChange(item.id, item.quantity + 1)}
                        disabled={busy}
                        className="flex h-6 w-6 items-center justify-center rounded-full text-stone-600 transition hover:bg-stone-100 disabled:opacity-30"
                        aria-label="افزایش تعداد"
                      >
                        +
                      </button>
                    </div>

                    <p className="w-20 shrink-0 text-left font-semibold text-stone-900 sm:w-24">
                      {formatPrice(item.lineTotal)}
                    </p>

                    <button
                      onClick={() => handleRemove(item.id)}
                      disabled={busy}
                      className="shrink-0 text-stone-400 transition hover:text-red-600 disabled:opacity-40"
                      aria-label="حذف از سبد خرید"
                      title="حذف"
                    >
                      <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M6 7h12M9 7V5a1 1 0 011-1h4a1 1 0 011 1v2m2 0-1 13a1 1 0 01-1 1H8a1 1 0 01-1-1L6 7h12z" />
                      </svg>
                    </button>
                  </div>
                </div>
              );
            })}

            <button
              onClick={clear}
              className="text-sm text-stone-400 underline-offset-2 transition hover:text-stone-700 hover:underline"
            >
              خالی کردن سبد خرید
            </button>
          </div>

          {/* خلاصه سفارش */}
          <div className="lg:col-span-1">
            <div className="sticky top-24 rounded-2xl border border-stone-200/80 bg-white p-6 shadow-[0_2px_16px_rgba(28,25,23,0.03)]">
              <h2 className="mb-4 font-semibold text-stone-900">خلاصه سفارش</h2>
              <div className="flex justify-between text-sm text-stone-500">
                <span>جمع {items.length} کالا</span>
                <span>{formatPrice(cart.total)}</span>
              </div>
              <p className="mt-1 text-xs text-stone-400">هزینه ارسال هنگام تسویه‌حساب محاسبه می‌شود.</p>
              <div className="mt-4 flex justify-between border-t border-stone-100 pt-4 text-base font-bold text-stone-900">
                <span>جمع کل</span>
                <span>{formatPrice(cart.total)}</span>
              </div>
              <button onClick={() => navigate('/checkout')} className="btn-primary mt-6 w-full">
                ادامه فرآیند خرید
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
