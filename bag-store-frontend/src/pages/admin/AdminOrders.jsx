import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import AdminNav from '../../components/admin/AdminNav.jsx';
import { fetchAllOrders } from '../../api/adminOrderApi';
import { formatPrice, formatDate } from '../../utils/format';
import { orderStatusLabel, ORDER_STATUS_COLORS, ORDER_STATUS_LABELS } from '../../utils/orderStatus';
import { orderItemsSummary } from '../../utils/orderItems';

export default function AdminOrders() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [statusFilter, setStatusFilter] = useState('');
  const [orderNumberQuery, setOrderNumberQuery] = useState('');

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page, statusFilter]);

  async function load() {
    setLoading(true);
    setError('');
    try {
      const params = { page, size: 20, sort: 'createdAt,desc' };
      if (statusFilter) params.status = statusFilter;
      if (orderNumberQuery.trim()) params.orderNumber = orderNumberQuery.trim();
      const res = await fetchAllOrders(params);
      setOrders(res.data.content);
      setTotalPages(res.data.totalPages);
    } catch (err) {
      setError('دریافت سفارش‌ها با خطا مواجه شد.');
    } finally {
      setLoading(false);
    }
  }

  function handleSearchSubmit(e) {
    e.preventDefault();
    setPage(0);
    load();
  }

  return (
    <div className="mx-auto max-w-5xl px-4 py-8">
      <h1 className="mb-1 text-xl font-semibold">پنل مدیریت</h1>
      <AdminNav />

      <h2 className="mb-3 text-lg font-medium">سفارش‌ها</h2>

      <div className="mb-4 flex flex-wrap gap-2">
        <select
          value={statusFilter}
          onChange={(e) => {
            setStatusFilter(e.target.value);
            setPage(0);
          }}
          className="rounded border px-3 py-2 text-sm"
        >
          <option value="">همه‌ی وضعیت‌ها</option>
          {Object.entries(ORDER_STATUS_LABELS).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </select>

        <form onSubmit={handleSearchSubmit} className="flex gap-2">
          <input
            value={orderNumberQuery}
            onChange={(e) => setOrderNumberQuery(e.target.value)}
            placeholder="جستجو با شماره سفارش"
            className="rounded border px-3 py-2 text-sm"
          />
          <button type="submit" className="rounded border px-3 py-2 text-sm">
            جستجو
          </button>
        </form>
      </div>

      {error && (
        <p className="mb-4 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
      )}

      {loading ? (
        <p className="text-gray-500">در حال بارگذاری...</p>
      ) : orders.length === 0 ? (
        <p className="rounded border bg-white p-8 text-center text-gray-500">سفارشی پیدا نشد.</p>
      ) : (
        <div className="divide-y rounded border bg-white">
          {orders.map((order) => (
            <Link
              key={order.id}
              to={`/admin/orders/${order.id}`}
              className="flex flex-wrap items-center justify-between gap-3 p-4 hover:bg-gray-50"
            >
              <div className="min-w-0 flex-1">
                <p className="truncate font-medium">{orderItemsSummary(order.items)}</p>
                <p className="text-xs text-gray-400">سفارش {order.orderNumber}</p>
                <p className="text-sm text-gray-500">{formatDate(order.createdAt)}</p>
              </div>
              <div className="flex shrink-0 items-center gap-4">
                <span
                  className={`rounded px-2 py-1 text-xs ${
                    ORDER_STATUS_COLORS[order.status] || 'bg-gray-100 text-gray-800'
                  }`}
                >
                  {orderStatusLabel(order.status)}
                </span>
                <span className="font-semibold">{formatPrice(order.totalAmount)}</span>
              </div>
            </Link>
          ))}
        </div>
      )}

      {totalPages > 1 && (
        <div className="mt-6 flex items-center justify-center gap-3">
          <button
            disabled={page === 0}
            onClick={() => setPage((p) => p - 1)}
            className="rounded border px-3 py-1 disabled:opacity-40"
          >
            قبلی
          </button>
          <span className="text-sm text-gray-600">
            صفحه {page + 1} از {totalPages}
          </span>
          <button
            disabled={page >= totalPages - 1}
            onClick={() => setPage((p) => p + 1)}
            className="rounded border px-3 py-1 disabled:opacity-40"
          >
            بعدی
          </button>
        </div>
      )}
    </div>
  );
}
