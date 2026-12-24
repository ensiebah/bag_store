import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import AdminNav from '../../components/admin/AdminNav.jsx';
import { fetchOrderForAdmin, updateOrderStatus } from '../../api/adminOrderApi';
import { formatPrice, formatDate } from '../../utils/format';
import { orderStatusLabel, ORDER_STATUS_COLORS, ORDER_STATUS_LABELS } from '../../utils/orderStatus';

export default function AdminOrderDetail() {
  const { id } = useParams();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [info, setInfo] = useState('');
  const [nextStatus, setNextStatus] = useState('');
  const [updating, setUpdating] = useState(false);

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  async function load() {
    setLoading(true);
    setError('');
    try {
      const res = await fetchOrderForAdmin(id);
      setOrder(res.data);
      setNextStatus(res.data.status);
    } catch (err) {
      setError('این سفارش پیدا نشد یا در دریافت آن خطایی رخ داد.');
    } finally {
      setLoading(false);
    }
  }

  async function handleUpdateStatus(e) {
    e.preventDefault();
    if (nextStatus === order.status) return;
    setError('');
    setInfo('');
    setUpdating(true);
    try {
      await updateOrderStatus(order.id, nextStatus);
      setInfo('وضعیت سفارش به‌روزرسانی شد.');
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'به‌روزرسانی وضعیت با خطا مواجه شد.');
    } finally {
      setUpdating(false);
    }
  }

  if (loading) {
    return <p className="mx-auto max-w-3xl px-4 py-8 text-gray-500">در حال بارگذاری...</p>;
  }

  if (error && !order) {
    return <p className="mx-auto max-w-3xl px-4 py-8 text-red-700">{error}</p>;
  }

  return (
    <div className="mx-auto max-w-3xl px-4 py-8">
      <h1 className="mb-1 text-xl font-semibold">پنل مدیریت</h1>
      <AdminNav />

      <div className="mb-4 flex items-center justify-between">
        <h2 className="text-lg font-medium">سفارش {order.orderNumber}</h2>
        <Link to="/admin/orders" className="text-sm text-gray-500 underline">
          بازگشت به لیست سفارش‌ها
        </Link>
      </div>

      {error && (
        <p className="mb-4 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
      )}
      {info && (
        <p className="mb-4 rounded bg-green-50 p-2 text-sm text-green-700">{info}</p>
      )}

      <div className="mb-6 flex items-center gap-3">
        <span
          className={`rounded px-2 py-1 text-xs ${
            ORDER_STATUS_COLORS[order.status] || 'bg-gray-100 text-gray-800'
          }`}
        >
          {orderStatusLabel(order.status)}
        </span>
        <span className="text-xs text-gray-400">ثبت‌شده در {formatDate(order.createdAt)}</span>
      </div>

      <form
        onSubmit={handleUpdateStatus}
        className="mb-6 flex flex-wrap items-center gap-2 rounded border bg-white p-4"
      >
        <label className="text-sm font-medium">تغییر وضعیت به:</label>
        <select
          value={nextStatus}
          onChange={(e) => setNextStatus(e.target.value)}
          className="rounded border px-3 py-1.5 text-sm"
        >
          {Object.entries(ORDER_STATUS_LABELS).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </select>
        <button
          type="submit"
          disabled={updating || nextStatus === order.status}
          className="rounded bg-gray-900 px-4 py-1.5 text-sm text-white disabled:opacity-50"
        >
          {updating ? 'در حال ثبت...' : 'ثبت تغییر'}
        </button>
      </form>

      <section className="mb-6 rounded border bg-white p-4">
        <h3 className="mb-3 font-medium">اقلام سفارش</h3>
        <div className="divide-y text-sm">
          {order.items.map((item) => (
            <div key={item.id} className="flex justify-between py-2">
              <span>
                {item.productName}
                {item.sku ? ` (${item.sku})` : ''} × {item.quantity}
              </span>
              <span>{formatPrice(item.totalPrice)}</span>
            </div>
          ))}
        </div>

        <div className="mt-3 space-y-1 border-t pt-3 text-sm">
          <div className="flex justify-between text-gray-600">
            <span>جمع اقلام</span>
            <span>{formatPrice(order.subtotal)}</span>
          </div>
          <div className="flex justify-between text-gray-600">
            <span>هزینه ارسال</span>
            <span>{formatPrice(order.shippingCost)}</span>
          </div>
          {order.discountAmount > 0 && (
            <div className="flex justify-between text-gray-600">
              <span>تخفیف</span>
              <span>-{formatPrice(order.discountAmount)}</span>
            </div>
          )}
          <div className="flex justify-between border-t pt-1 font-bold">
            <span>جمع کل</span>
            <span>{formatPrice(order.totalAmount)}</span>
          </div>
        </div>
      </section>

      <section className="rounded border bg-white p-4">
        <h3 className="mb-3 font-medium">آدرس ارسال و مشتری</h3>
        <p className="text-sm text-gray-700">
          {order.shippingProvince}، {order.shippingCity}، {order.shippingAddress}
          {order.shippingBuildingNumber ? `، پلاک ${order.shippingBuildingNumber}` : ''}
          {order.shippingUnit ? `، واحد ${order.shippingUnit}` : ''}
        </p>
        <p className="mt-1 text-sm text-gray-500">کد پستی: {order.shippingPostalCode}</p>
        {order.recipientPhone && (
          <p className="mt-1 text-sm text-gray-500">شماره تماس: {order.recipientPhone}</p>
        )}
      </section>
    </div>
  );
}
