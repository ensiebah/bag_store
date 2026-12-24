import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { fetchMyOrders, cancelOrder } from '../api/orderApi';
import { createPayment } from '../api/paymentApi';
import { formatPrice } from '../utils/format';

/**
 * Surfaces any orders the user has left sitting in PENDING_PAYMENT, with
 * one-click actions to either continue paying or cancel them - right on
 * the Cart page, not buried inside a specific order's detail page.
 *
 * This directly answers the "I put something in my cart, now how do I
 * even find/finish/cancel that pending order?" confusion - the answer
 * shouldn't require the user to already know an order detail page
 * exists.
 */
export default function PendingOrdersBanner() {
  const [pendingOrders, setPendingOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [busyOrderId, setBusyOrderId] = useState(null);
  const [confirmingCancelId, setConfirmingCancelId] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    load();
  }, []);

  async function load() {
    try {
      const res = await fetchMyOrders({ size: 20, sort: 'createdAt,desc' });
      setPendingOrders(res.data.content.filter((o) => o.status === 'PENDING_PAYMENT'));
    } catch {
      // Silent - this is a supplementary banner, not the main content of
      // the page it's shown on. The Orders page itself will surface any
      // real loading error.
    } finally {
      setLoading(false);
    }
  }

  async function handleContinuePayment(orderId) {
    setError('');
    setBusyOrderId(orderId);
    try {
      const res = await createPayment({ orderId, gateway: 'mock' });
      window.location.href = res.data.paymentUrl;
    } catch (err) {
      setError(err.response?.data?.message || 'شروع پرداخت با خطا مواجه شد.');
      setBusyOrderId(null);
    }
  }

  async function handleConfirmCancel(orderId) {
    setError('');
    setBusyOrderId(orderId);
    try {
      await cancelOrder(orderId);
      setPendingOrders((prev) => prev.filter((o) => o.id !== orderId));
    } catch (err) {
      setError(err.response?.data?.message || 'لغو سفارش با خطا مواجه شد.');
    } finally {
      setBusyOrderId(null);
      setConfirmingCancelId(null);
    }
  }

  if (loading || pendingOrders.length === 0) {
    return null;
  }

  return (
    <div className="mb-6 rounded border border-yellow-300 bg-yellow-50 p-4">
      <p className="mb-3 text-sm font-medium text-yellow-800">
        {pendingOrders.length === 1
          ? 'یک سفارش در انتظار پرداخت دارید:'
          : `${pendingOrders.length} سفارش در انتظار پرداخت دارید:`}
      </p>

      {error && <p className="mb-2 text-sm text-red-700">{error}</p>}

      <div className="space-y-2">
        {pendingOrders.map((order) => (
          <div
            key={order.id}
            className="flex flex-wrap items-center justify-between gap-2 rounded border bg-white p-3"
          >
            <div className="text-sm">
              <Link to={`/orders/${order.id}`} className="font-medium underline">
                سفارش {order.orderNumber}
              </Link>
              <span className="mr-2 text-gray-500">{formatPrice(order.totalAmount)}</span>
            </div>

            {confirmingCancelId === order.id ? (
              <div className="flex items-center gap-2 text-sm">
                <span className="text-gray-700">لغو شود؟</span>
                <button
                  onClick={() => handleConfirmCancel(order.id)}
                  disabled={busyOrderId === order.id}
                  className="rounded bg-red-600 px-3 py-1 text-white disabled:opacity-50"
                >
                  {busyOrderId === order.id ? 'در حال لغو...' : 'بله، لغو کن'}
                </button>
                <button
                  onClick={() => setConfirmingCancelId(null)}
                  disabled={busyOrderId === order.id}
                  className="rounded border px-3 py-1"
                >
                  انصراف
                </button>
              </div>
            ) : (
              <div className="flex gap-2">
                <button
                  onClick={() => handleContinuePayment(order.id)}
                  disabled={busyOrderId === order.id}
                  className="rounded bg-gray-900 px-3 py-1 text-sm text-white disabled:opacity-50"
                >
                  {busyOrderId === order.id ? 'در حال انتقال...' : 'ادامه پرداخت'}
                </button>
                <button
                  onClick={() => setConfirmingCancelId(order.id)}
                  disabled={busyOrderId === order.id}
                  className="rounded border border-red-600 px-3 py-1 text-sm text-red-600 disabled:opacity-50"
                >
                  لغو سفارش
                </button>
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
