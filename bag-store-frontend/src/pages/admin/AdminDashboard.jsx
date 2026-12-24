import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import AdminNav from '../../components/admin/AdminNav.jsx';
import { fetchDashboardStats } from '../../api/dashboardApi';
import { formatPrice } from '../../utils/format';
import { orderStatusLabel, ORDER_STATUS_COLORS } from '../../utils/orderStatus';

function StatCard({ label, value }) {
  return (
    <div className="rounded border bg-white p-4">
      <p className="text-sm text-gray-500">{label}</p>
      <p className="mt-1 text-2xl font-bold">{value}</p>
    </div>
  );
}

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchDashboardStats()
      .then((res) => setStats(res.data))
      .catch(() => setError('دریافت آمار داشبورد با خطا مواجه شد.'))
      .finally(() => setLoading(false));
  }, []);

  // Only show statuses that actually have at least one order, so an
  // empty store doesn't show seven zero-rows.
  const activeStatuses = stats
    ? Object.entries(stats.ordersByStatus).filter(([, count]) => count > 0)
    : [];

  const maxStatusCount = activeStatuses.length
    ? Math.max(...activeStatuses.map(([, count]) => count))
    : 0;

  return (
    <div className="mx-auto max-w-6xl px-4 py-8">
      <h1 className="mb-1 text-xl font-semibold">پنل مدیریت</h1>
      <p className="mb-4 text-sm text-gray-500">
        از اینجا می‌تونی دسته‌بندی و محصول (آگهی) اضافه کنی.
      </p>

      <AdminNav />

      {error && (
        <p className="mb-4 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
      )}

      {loading ? (
        <p className="mb-6 text-gray-500">در حال بارگذاری آمار...</p>
      ) : stats ? (
        <div className="mb-8 space-y-6">
          <div className="grid gap-3 sm:grid-cols-4">
            <StatCard label="درآمد کل" value={formatPrice(stats.totalRevenue)} />
            <StatCard label="تعداد سفارش‌ها" value={stats.totalOrders} />
            <StatCard label="تعداد کاربران" value={stats.totalUsers} />
            <StatCard label="تعداد محصولات" value={stats.totalProducts} />
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div className="rounded border bg-white p-4">
              <h3 className="mb-3 font-medium">سفارش‌ها بر اساس وضعیت</h3>
              {activeStatuses.length === 0 ? (
                <p className="text-sm text-gray-400">هنوز سفارشی ثبت نشده.</p>
              ) : (
                <div className="space-y-2">
                  {activeStatuses.map(([status, count]) => (
                    <div key={status} className="flex items-center gap-2 text-sm">
                      <span
                        className={`w-28 shrink-0 rounded px-2 py-0.5 text-center text-xs ${
                          ORDER_STATUS_COLORS[status] || 'bg-gray-100 text-gray-800'
                        }`}
                      >
                        {orderStatusLabel(status)}
                      </span>
                      <div className="h-2 flex-1 overflow-hidden rounded bg-gray-100">
                        <div
                          className="h-full rounded bg-gray-700"
                          style={{ width: `${(count / maxStatusCount) * 100}%` }}
                        />
                      </div>
                      <span className="w-6 text-left text-gray-600">{count}</span>
                    </div>
                  ))}
                </div>
              )}
            </div>

            <div className="rounded border bg-white p-4">
              <h3 className="mb-3 font-medium">پرفروش‌ترین محصولات</h3>
              {stats.topProducts.length === 0 ? (
                <p className="text-sm text-gray-400">هنوز فروشی ثبت نشده.</p>
              ) : (
                <ol className="space-y-2 text-sm">
                  {stats.topProducts.map((p, i) => (
                    <li key={p.productName} className="flex justify-between">
                      <span>
                        {i + 1}. {p.productName}
                      </span>
                      <span className="text-gray-500">{p.quantitySold} عدد فروخته‌شده</span>
                    </li>
                  ))}
                </ol>
              )}
            </div>
          </div>
        </div>
      ) : null}

      <div className="grid gap-4 sm:grid-cols-2">
        <Link
          to="/admin/categories"
          className="rounded border bg-white p-5 hover:border-gray-400"
        >
          <h2 className="font-medium">دسته‌بندی‌ها</h2>
          <p className="mt-1 text-sm text-gray-500">
            قبل از ثبت اولین محصول، حداقل یک دسته‌بندی بساز.
          </p>
        </Link>

        <Link
          to="/admin/products"
          className="rounded border bg-white p-5 hover:border-gray-400"
        >
          <h2 className="font-medium">محصولات</h2>
          <p className="mt-1 text-sm text-gray-500">
            افزودن، ویرایش و حذف محصولات، تصاویر و تنوع‌ها (رنگ/سایز/موجودی).
          </p>
        </Link>

        <Link
          to="/admin/orders"
          className="rounded border bg-white p-5 hover:border-gray-400"
        >
          <h2 className="font-medium">سفارش‌ها</h2>
          <p className="mt-1 text-sm text-gray-500">
            مشاهده‌ی سفارش‌های مشتری‌ها و تغییر وضعیت (پرداخت، ارسال، تحویل و...).
          </p>
        </Link>

        <Link
          to="/admin/coupons"
          className="rounded border bg-white p-5 hover:border-gray-400"
        >
          <h2 className="font-medium">کدهای تخفیف</h2>
          <p className="mt-1 text-sm text-gray-500">
            ساخت کد تخفیف درصدی یا مبلغ ثابت، با محدودیت تعداد استفاده و تاریخ انقضا.
          </p>
        </Link>

        <Link
          to="/admin/users"
          className="rounded border bg-white p-5 hover:border-gray-400"
        >
          <h2 className="font-medium">کاربران</h2>
          <p className="mt-1 text-sm text-gray-500">
            تبدیل یک کاربر به ادمین، یا مسدود/فعال کردن حساب‌ها.
          </p>
        </Link>
      </div>
    </div>
  );
}
