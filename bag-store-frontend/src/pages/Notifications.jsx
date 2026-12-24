import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { fetchNotifications, markNotificationRead } from '../api/notificationApi';
import { useNotifications } from '../context/NotificationContext.jsx';
import { formatDate } from '../utils/format';
import AccountBanner from '../components/AccountBanner.jsx';
import Seo from '../components/Seo.jsx';

const TYPE_LABELS = {
  ORDER_CREATED: 'سفارش جدید',
  PAYMENT_SUCCESS: 'پرداخت موفق',
  ORDER_SHIPPED: 'ارسال سفارش',
  ORDER_DELIVERED: 'تحویل سفارش',
  PRODUCT_BACK_IN_STOCK: 'موجود شدن کالا',
  GENERAL: 'اعلان عمومی',
};

const TYPE_ICONS = {
  ORDER_CREATED: (
    <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M9 2l1 2h4l1-2M5 8h14l-1.5 12.5a1 1 0 01-1 .9H7.5a1 1 0 01-1-.9L5 8z" />
    </svg>
  ),
  PAYMENT_SUCCESS: (
    <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
    </svg>
  ),
  ORDER_SHIPPED: (
    <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M13 16V6a1 1 0 00-1-1H4a1 1 0 00-1 1v10a1 1 0 001 1h9zm0-1a1 1 0 01-1 1H9m4-1V8a1 1 0 011-1h2.586a1 1 0 01.707.293l3.414 3.414a1 1 0 01.293.707V16a1 1 0 01-1 1h-1" />
    </svg>
  ),
  ORDER_DELIVERED: (
    <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M5 13l4 4L19 7" />
    </svg>
  ),
  PRODUCT_BACK_IN_STOCK: (
    <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
    </svg>
  ),
  GENERAL: (
    <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M15 17h5l-1.4-1.4A2 2 0 0118 14.2V11a6 6 0 10-12 0v3.2c0 .5-.2 1-.6 1.4L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />
    </svg>
  ),
};

export default function Notifications() {
  const { refresh } = useNotifications();
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchNotifications({ size: 30 })
      .then((res) => setNotifications(res.data.content))
      .catch(() => setError('دریافت اعلان‌ها با خطا مواجه شد.'))
      .finally(() => setLoading(false));
  }, []);

  async function handleOpen(notification) {
    if (notification.read) return;
    try {
      await markNotificationRead(notification.id);
      setNotifications((prev) =>
        prev.map((n) => (n.id === notification.id ? { ...n, read: true } : n))
      );
      refresh();
    } catch {
      // non-critical - the notification just stays marked unread
    }
  }

  return (
    <div>
      <Seo title="اعلان‌ها" path="/notifications" noindex />
      <AccountBanner title="اعلان‌ها" subtitle="آخرین بروزرسانی‌های سفارش و حساب شما" />

      <div className="mx-auto max-w-2xl px-4 py-10 md:py-14">
        {error && (
          <p className="mb-4 rounded-xl bg-red-50 p-3 text-sm text-red-700">{error}</p>
        )}

        {loading ? (
          <p className="text-sm text-stone-400">در حال بارگذاری...</p>
        ) : notifications.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-stone-300 bg-white/60 p-10 text-center">
            <p className="text-sm text-stone-500">فعلاً اعلانی برای شما ثبت نشده.</p>
            <Link to="/" className="mt-3 inline-block text-sm font-medium text-[#2a231c] underline">
              مشاهده محصولات
            </Link>
          </div>
        ) : (
          <div className="space-y-2">
            {notifications.map((n) => (
              <button
                key={n.id}
                onClick={() => handleOpen(n)}
                className={`flex w-full items-start gap-4 rounded-2xl p-4 text-right shadow-[0_2px_16px_rgba(42,35,28,0.04)] transition ${
                  n.read ? 'bg-white/70' : 'bg-white'
                }`}
              >
                <span
                  className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-full ${
                    n.read ? 'bg-stone-100 text-stone-400' : 'bg-[#2a231c] text-[#f0e9de]'
                  }`}
                  aria-hidden="true"
                >
                  {TYPE_ICONS[n.type] ?? TYPE_ICONS.GENERAL}
                </span>

                <span className="min-w-0 flex-1">
                  <span className="flex items-center justify-between gap-2">
                    <span className={`text-sm ${n.read ? 'text-stone-600' : 'font-semibold text-stone-900'}`}>
                      {n.title}
                    </span>
                    {!n.read && (
                      <span className="h-2 w-2 shrink-0 rounded-full bg-[#c4a574]" aria-label="خوانده‌نشده" />
                    )}
                  </span>
                  <span className="mt-1 block text-sm text-stone-500">{n.message}</span>
                  <span className="mt-2 block text-xs text-stone-400">
                    {TYPE_LABELS[n.type] ?? n.type} · {formatDate(n.createdAt)}
                  </span>
                </span>
              </button>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
