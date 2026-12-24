import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { fetchMyOrders } from '../api/orderApi';
import { formatPrice, formatDate } from '../utils/format';
import { orderStatusLabel, ORDER_STATUS_COLORS } from '../utils/orderStatus';
import { orderItemsSummary } from '../utils/orderItems';
import AccountBanner from '../components/AccountBanner.jsx';
import Seo from '../components/Seo.jsx';

export default function Orders() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page]);

  async function load() {
    setLoading(true);
    setError('');
    try {
      const res = await fetchMyOrders({ page, size: 10, sort: 'createdAt,desc' });
      setOrders(res.data.content);
      setTotalPages(res.data.totalPages);
    } catch {
      setError('دریافت سفارش‌ها با خطا مواجه شد.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div>
      <Seo title="سفارش‌های من" path="/orders" noindex />
      <AccountBanner title="سفارش‌های من" subtitle="تاریخچه و وضعیت سفارش‌های شما" />

      <div className="mx-auto max-w-4xl px-4 py-10 md:py-14">
        {loading && <p className="text-sm text-stone-400">در حال بارگذاری...</p>}
        {error && <p className="rounded-xl bg-red-50 p-3 text-sm text-red-700">{error}</p>}

        {!loading && !error && orders.length === 0 && (
          <div className="rounded-2xl border border-dashed border-stone-300 bg-white/60 p-10 text-center">
            <p className="text-sm text-stone-500">هنوز سفارشی ثبت نکرده‌اید.</p>
            <Link to="/shop" className="mt-3 inline-block text-sm font-medium text-[#2a231c] underline">
              مشاهده محصولات
            </Link>
          </div>
        )}

        <div className="space-y-3">
          {orders.map((order) => (
            <Link
              key={order.id}
              to={`/orders/${order.id}`}
              className="flex items-center justify-between rounded-2xl bg-white/90 p-5 shadow-[0_2px_20px_rgba(42,35,28,0.04)] transition hover:shadow-[0_8px_28px_rgba(42,35,28,0.08)]"
            >
              <div>
                <p className="text-sm font-semibold text-stone-900">{orderItemsSummary(order.items)}</p>
                <p className="mt-0.5 text-xs text-stone-400">سفارش {order.orderNumber}</p>
                <p className="mt-1 text-xs text-stone-400">{formatDate(order.createdAt)}</p>
              </div>

              <div className="flex items-center gap-4">
                <span
                  className={`rounded-full border px-3 py-1 text-xs font-medium ${
                    ORDER_STATUS_COLORS[order.status] || 'bg-stone-100 text-stone-700 border-stone-200'
                  }`}
                >
                  {orderStatusLabel(order.status)}
                </span>
                <span className="text-sm font-semibold text-[#2a231c]">
                  {formatPrice(order.totalAmount)}
                </span>
              </div>
            </Link>
          ))}
        </div>

        {totalPages > 1 && (
          <div className="mt-8 flex items-center justify-center gap-3">
            <button
              disabled={page === 0}
              onClick={() => setPage((p) => p - 1)}
              className="btn-secondary !px-5 !py-2 disabled:opacity-40"
            >
              قبلی
            </button>
            <span className="text-sm text-stone-500">
              صفحه {page + 1} از {totalPages}
            </span>
            <button
              disabled={page >= totalPages - 1}
              onClick={() => setPage((p) => p + 1)}
              className="btn-secondary !px-5 !py-2 disabled:opacity-40"
            >
              بعدی
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
