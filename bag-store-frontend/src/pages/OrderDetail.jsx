import { useEffect, useState } from 'react';
import { useParams, useLocation } from 'react-router-dom';
import { fetchOrder, cancelOrder } from '../api/orderApi';
import { createPayment } from '../api/paymentApi';
import { formatPrice, formatDate } from '../utils/format';
import { orderStatusLabel, ORDER_STATUS_COLORS } from '../utils/orderStatus';
import AccountBanner from '../components/AccountBanner.jsx';
import Seo from '../components/Seo.jsx';

export default function OrderDetail() {
  const { id } = useParams();
  const location = useLocation();

  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [retryingPayment, setRetryingPayment] = useState(false);
  const [cancelling, setCancelling] = useState(false);
  const [confirmingCancel, setConfirmingCancel] = useState(false);

  const paymentJustCompleted = location.state?.paymentJustCompleted;

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  async function load() {
    setLoading(true);
    setError('');
    try {
      const res = await fetchOrder(id);
      setOrder(res.data);
    } catch {
      setError('این سفارش پیدا نشد یا در دریافت آن خطایی رخ داد.');
    } finally {
      setLoading(false);
    }
  }

  async function handleRetryPayment() {
    setRetryingPayment(true);
    setError('');
    try {
      const res = await createPayment({ orderId: order.id, gateway: 'mock' });
      window.location.href = res.data.paymentUrl;
    } catch (err) {
      setError(err.response?.data?.message || 'شروع پرداخت با خطا مواجه شد.');
      setRetryingPayment(false);
    }
  }

  async function handleConfirmCancel() {
    setCancelling(true);
    setError('');
    try {
      const res = await cancelOrder(order.id);
      setOrder(res.data);
    } catch (err) {
      setError(err.response?.data?.message || 'لغو سفارش با خطا مواجه شد.');
    } finally {
      setCancelling(false);
      setConfirmingCancel(false);
    }
  }

  if (loading) {
    return (
      <div>
        <AccountBanner title="سفارش" />
        <p className="mx-auto max-w-3xl px-4 py-10 text-sm text-stone-400">در حال بارگذاری...</p>
      </div>
    );
  }

  if (error || !order) {
    return (
      <div>
        <AccountBanner title="سفارش" />
        <p className="mx-auto max-w-3xl px-4 py-10 text-sm text-red-700">{error}</p>
      </div>
    );
  }

  return (
    <div>
      <Seo title="جزئیات سفارش" path={`/orders/${id}`} noindex />
      <AccountBanner
        title={`سفارش ${order.orderNumber}`}
        subtitle={`ثبت‌شده در ${formatDate(order.createdAt)}`}
      />

      <div className="mx-auto max-w-3xl px-4 py-10 md:py-14">
        {paymentJustCompleted === true && (
          <p className="mb-5 rounded-xl bg-emerald-50 p-3 text-sm text-emerald-700">
            پرداخت با موفقیت انجام شد.
          </p>
        )}
        {paymentJustCompleted === false && (
          <p className="mb-5 rounded-xl bg-red-50 p-3 text-sm text-red-700">
            پرداخت لغو شد یا ناموفق بود. می‌توانید دوباره تلاش کنید.
          </p>
        )}

        <div className="mb-6 flex items-center justify-end">
          <span
            className={`rounded-full border px-3 py-1 text-xs font-medium ${
              ORDER_STATUS_COLORS[order.status] || 'bg-stone-100 text-stone-700 border-stone-200'
            }`}
          >
            {orderStatusLabel(order.status)}
          </span>
        </div>

        {order.status === 'PENDING_PAYMENT' && (
          <div className="mb-6 rounded-2xl border border-amber-200 bg-amber-50 p-5">
            <p className="mb-3 text-sm text-amber-800">این سفارش هنوز پرداخت نشده است.</p>
            {confirmingCancel ? (
              <div className="flex flex-wrap items-center gap-2 text-sm">
                <span className="text-amber-900">مطمئنید می‌خواهید این سفارش را لغو کنید؟</span>
                <button
                  onClick={handleConfirmCancel}
                  disabled={cancelling}
                  className="rounded-full bg-red-700 px-4 py-1.5 text-xs font-medium text-white transition hover:bg-red-800 disabled:opacity-50"
                >
                  {cancelling ? 'در حال لغو...' : 'بله، لغو کن'}
                </button>
                <button
                  onClick={() => setConfirmingCancel(false)}
                  disabled={cancelling}
                  className="rounded-full border border-stone-300 px-4 py-1.5 text-xs"
                >
                  انصراف
                </button>
              </div>
            ) : (
              <div className="flex flex-wrap gap-2">
                <button
                  onClick={handleRetryPayment}
                  disabled={retryingPayment}
                  className="btn-primary !px-5 !py-2 text-sm disabled:opacity-50"
                >
                  {retryingPayment ? 'در حال انتقال...' : 'ادامه پرداخت'}
                </button>
                <button
                  onClick={() => setConfirmingCancel(true)}
                  disabled={retryingPayment}
                  className="rounded-full border border-red-300 px-5 py-2 text-sm text-red-700 transition hover:bg-red-50 disabled:opacity-50"
                >
                  لغو سفارش
                </button>
              </div>
            )}
          </div>
        )}

        <section className="mb-5 rounded-2xl bg-white/90 p-6 shadow-[0_2px_20px_rgba(42,35,28,0.04)]">
          <h2 className="mb-4 text-sm font-semibold text-stone-800">اقلام سفارش</h2>
          <div className="divide-y divide-stone-100 text-sm">
            {order.items.map((item) => (
              <div key={item.id} className="flex justify-between py-2.5 text-stone-700">
                <span>
                  {item.productName}
                  {item.sku ? ` (${item.sku})` : ''} × {item.quantity}
                </span>
                <span className="font-medium text-stone-900">{formatPrice(item.totalPrice)}</span>
              </div>
            ))}
          </div>

          <div className="mt-4 space-y-1.5 border-t border-stone-100 pt-4 text-sm">
            <div className="flex justify-between text-stone-500">
              <span>جمع اقلام</span>
              <span>{formatPrice(order.subtotal)}</span>
            </div>
            <div className="flex justify-between text-stone-500">
              <span>هزینه ارسال</span>
              <span>{formatPrice(order.shippingCost)}</span>
            </div>
            {order.discountAmount > 0 && (
              <div className="flex justify-between text-stone-500">
                <span>تخفیف</span>
                <span>-{formatPrice(order.discountAmount)}</span>
              </div>
            )}
            <div className="flex justify-between border-t border-stone-100 pt-2 text-base font-semibold text-[#2a231c]">
              <span>جمع کل</span>
              <span>{formatPrice(order.totalAmount)}</span>
            </div>
          </div>
        </section>

        <section className="rounded-2xl bg-white/90 p-6 shadow-[0_2px_20px_rgba(42,35,28,0.04)]">
          <h2 className="mb-3 text-sm font-semibold text-stone-800">آدرس ارسال</h2>
          <p className="text-sm text-stone-600">
            {order.shippingProvince}، {order.shippingCity}، {order.shippingAddress}
            {order.shippingBuildingNumber ? `، پلاک ${order.shippingBuildingNumber}` : ''}
            {order.shippingUnit ? `، واحد ${order.shippingUnit}` : ''}
          </p>
          <p className="mt-1.5 text-sm text-stone-400">کد پستی: {order.shippingPostalCode}</p>
          {order.recipientPhone && (
            <p className="mt-1.5 text-sm text-stone-400">شماره تماس: {order.recipientPhone}</p>
          )}
        </section>
      </div>
    </div>
  );
}
