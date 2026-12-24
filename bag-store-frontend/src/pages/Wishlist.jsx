import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useWishlist } from '../context/WishlistContext.jsx';
import { resolveImageUrl } from '../utils/format';
import AccountBanner from '../components/AccountBanner.jsx';
import Seo from '../components/Seo.jsx';

function formatPrice(value) {
  if (value === null || value === undefined) return '';
  return new Intl.NumberFormat('fa-IR').format(value) + ' تومان';
}

export default function Wishlist() {
  const { wishlist, loading, removeProduct } = useWishlist();
  const [busyProductId, setBusyProductId] = useState(null);
  const [error, setError] = useState('');

  async function handleRemove(productId) {
    setError('');
    setBusyProductId(productId);
    try {
      await removeProduct(productId);
    } catch (err) {
      setError(err.response?.data?.message || 'حذف از علاقه‌مندی‌ها ناموفق بود.');
    } finally {
      setBusyProductId(null);
    }
  }

  if (loading && !wishlist) {
    return (
      <div>
        <AccountBanner title="علاقه‌مندی‌ها" />
        <p className="mx-auto max-w-6xl px-4 py-10 text-sm text-stone-400">
          در حال بارگذاری علاقه‌مندی‌ها...
        </p>
      </div>
    );
  }

  const items = wishlist?.items ?? [];

  return (
    <div>
      <Seo title="علاقه‌مندی‌ها" path="/wishlist" noindex />
      <AccountBanner
        title="علاقه‌مندی‌ها"
        subtitle={items.length > 0 ? `${items.length} کالا در لیست شما` : 'کالاهایی که نشان کرده‌اید'}
      />

      <div className="mx-auto max-w-6xl px-4 py-10 md:py-14">
        {error && (
          <p className="mb-4 rounded-xl bg-red-50 p-3 text-sm text-red-700">{error}</p>
        )}

        {items.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-stone-300 bg-white/60 p-10 text-center">
            <p className="text-sm text-stone-500">لیست علاقه‌مندی‌های شما خالی است.</p>
            <Link to="/shop" className="mt-3 inline-block text-sm font-medium text-[#2a231c] underline">
              مشاهده محصولات
            </Link>
          </div>
        ) : (
          <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-4">
            {items.map((item) => (
              <div key={item.id} className="product-card group">
                <button
                  onClick={() => handleRemove(item.productId)}
                  disabled={busyProductId === item.productId}
                  aria-label="حذف از علاقه‌مندی‌ها"
                  className="absolute left-2.5 top-2.5 z-10 flex h-8 w-8 items-center justify-center rounded-full bg-white/90 text-[#a83a3a] shadow-sm transition hover:bg-white disabled:opacity-50"
                >
                  <svg className="h-4 w-4" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                    <path d="M12 21s-6.7-4.35-9.3-8.1C1.1 10.6 1.6 7.4 4.2 5.9c2.1-1.2 4.4-.6 5.9 1.1L12 8.9l1.9-1.9c1.5-1.7 3.8-2.3 5.9-1.1 2.6 1.5 3.1 4.7 1.5 7-2.6 3.75-9.3 8.1-9.3 8.1z" />
                  </svg>
                </button>

                <Link to={`/products/${item.productId}`} className="aspect-square w-full bg-stone-100">
                  {item.productImageUrl ? (
                    <img
                      src={resolveImageUrl(item.productImageUrl)}
                      alt={item.productName}
                      className="h-full w-full object-cover transition duration-500 group-hover:scale-105"
                    />
                  ) : (
                    <div className="flex h-full items-center justify-center text-xs text-stone-400">
                      بدون تصویر
                    </div>
                  )}
                </Link>

                <div className="flex flex-1 flex-col gap-1 p-3">
                  <Link to={`/products/${item.productId}`}>
                    <h3 className="text-sm font-medium text-stone-800 line-clamp-2">
                      {item.productName}
                    </h3>
                  </Link>
                  <p className="mt-auto text-sm font-semibold text-[#2a231c]">
                    {formatPrice(item.price)}
                  </p>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
