import { useEffect, useState } from 'react';
import AdminNav from '../../components/admin/AdminNav.jsx';
import {
  fetchCoupons,
  createCoupon,
  deactivateCoupon,
  deleteCoupon,
} from '../../api/adminCouponApi';
import { formatPrice, formatDate } from '../../utils/format';

const DISCOUNT_TYPE_LABELS = {
  PERCENTAGE: 'درصدی',
  FIXED_AMOUNT: 'مبلغ ثابت',
};

const emptyForm = {
  code: '',
  discountType: 'PERCENTAGE',
  discountValue: '',
  minimumOrderAmount: '',
  maximumDiscountAmount: '',
  expiresAt: '',
  usageLimit: '',
  perUserLimit: '1',
};

export default function AdminCoupons() {
  const [coupons, setCoupons] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [form, setForm] = useState(emptyForm);
  const [submitting, setSubmitting] = useState(false);
  const [busyId, setBusyId] = useState(null);

  useEffect(() => {
    load();
  }, []);

  async function load() {
    setLoading(true);
    setError('');
    try {
      const res = await fetchCoupons({ size: 50, sort: 'id,desc' });
      setCoupons(res.data.content);
    } catch (err) {
      setError('دریافت کدهای تخفیف با خطا مواجه شد.');
    } finally {
      setLoading(false);
    }
  }

  function set(field) {
    return (e) => setForm((f) => ({ ...f, [field]: e.target.value }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await createCoupon({
        code: form.code.trim().toUpperCase(),
        discountType: form.discountType,
        discountValue: Number(form.discountValue),
        minimumOrderAmount: form.minimumOrderAmount ? Number(form.minimumOrderAmount) : undefined,
        maximumDiscountAmount: form.maximumDiscountAmount
          ? Number(form.maximumDiscountAmount)
          : undefined,
        // datetime-local gives "YYYY-MM-DDTHH:mm" which is already a
        // valid ISO-8601 local date-time string for Jackson/LocalDateTime.
        expiresAt: form.expiresAt || undefined,
        usageLimit: form.usageLimit ? Number(form.usageLimit) : undefined,
        perUserLimit: form.perUserLimit ? Number(form.perUserLimit) : undefined,
        active: true,
      });
      setForm(emptyForm);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'ساخت کد تخفیف با خطا مواجه شد.');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDeactivate(id) {
    setError('');
    setBusyId(id);
    try {
      await deactivateCoupon(id);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'غیرفعال کردن کد با خطا مواجه شد.');
    } finally {
      setBusyId(null);
    }
  }

  async function handleDelete(id) {
    if (!window.confirm('این کد تخفیف حذف بشه؟')) return;
    setError('');
    setBusyId(id);
    try {
      await deleteCoupon(id);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'حذف کد با خطا مواجه شد.');
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="mx-auto max-w-4xl px-4 py-8">
      <h1 className="mb-1 text-xl font-semibold">پنل مدیریت</h1>
      <AdminNav />

      <h2 className="mb-3 text-lg font-medium">کدهای تخفیف</h2>

      {error && (
        <p className="mb-4 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
      )}

      <form
        onSubmit={handleSubmit}
        className="mb-6 grid gap-3 rounded border bg-white p-4 sm:grid-cols-2"
      >
        <div>
          <label className="mb-1 block text-sm font-medium">کد تخفیف *</label>
          <input
            required
            value={form.code}
            onChange={set('code')}
            className="w-full rounded border px-3 py-2"
            placeholder="مثلاً SUMMER20"
          />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">نوع تخفیف *</label>
          <select
            value={form.discountType}
            onChange={set('discountType')}
            className="w-full rounded border px-3 py-2"
          >
            <option value="PERCENTAGE">درصدی (مثلاً ۲۰٪)</option>
            <option value="FIXED_AMOUNT">مبلغ ثابت (تومان)</option>
          </select>
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">
            مقدار تخفیف * {form.discountType === 'PERCENTAGE' ? '(٪)' : '(تومان)'}
          </label>
          <input
            required
            type="number"
            min={0}
            value={form.discountValue}
            onChange={set('discountValue')}
            className="w-full rounded border px-3 py-2"
          />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">حداقل مبلغ سفارش (اختیاری)</label>
          <input
            type="number"
            min={0}
            value={form.minimumOrderAmount}
            onChange={set('minimumOrderAmount')}
            className="w-full rounded border px-3 py-2"
          />
        </div>

        {form.discountType === 'PERCENTAGE' && (
          <div>
            <label className="mb-1 block text-sm font-medium">سقف مبلغ تخفیف (اختیاری)</label>
            <input
              type="number"
              min={0}
              value={form.maximumDiscountAmount}
              onChange={set('maximumDiscountAmount')}
              className="w-full rounded border px-3 py-2"
            />
          </div>
        )}

        <div>
          <label className="mb-1 block text-sm font-medium">تاریخ انقضا (اختیاری)</label>
          <input
            type="datetime-local"
            value={form.expiresAt}
            onChange={set('expiresAt')}
            className="w-full rounded border px-3 py-2"
          />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">
            سقف تعداد استفاده کل (اختیاری)
          </label>
          <input
            type="number"
            min={0}
            value={form.usageLimit}
            onChange={set('usageLimit')}
            className="w-full rounded border px-3 py-2"
            placeholder="خالی = نامحدود"
          />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">سقف استفاده هر کاربر</label>
          <input
            type="number"
            min={0}
            value={form.perUserLimit}
            onChange={set('perUserLimit')}
            className="w-full rounded border px-3 py-2"
          />
        </div>

        <div className="sm:col-span-2">
          <button
            type="submit"
            disabled={submitting}
            className="rounded bg-gray-900 px-4 py-2 text-white disabled:opacity-50"
          >
            {submitting ? 'در حال ثبت...' : 'ساخت کد تخفیف'}
          </button>
        </div>
      </form>

      {loading ? (
        <p className="text-gray-500">در حال بارگذاری...</p>
      ) : coupons.length === 0 ? (
        <p className="text-gray-500">هنوز کد تخفیفی ثبت نشده.</p>
      ) : (
        <div className="divide-y rounded border bg-white">
          {coupons.map((c) => (
            <div key={c.id} className="flex flex-wrap items-center gap-3 p-3">
              <div className="min-w-[140px] flex-1">
                <p className="font-mono font-medium">{c.code}</p>
                <p className="text-xs text-gray-500">
                  {DISCOUNT_TYPE_LABELS[c.discountType]}{' '}
                  {c.discountType === 'PERCENTAGE'
                    ? `${c.discountValue}٪`
                    : formatPrice(c.discountValue)}
                  {c.expiresAt ? ` · انقضا: ${formatDate(c.expiresAt)}` : ''}
                </p>
              </div>

              <span className="text-xs text-gray-400">
                استفاده‌شده: {c.usedCount ?? 0}
                {c.usageLimit ? ` / ${c.usageLimit}` : ''}
              </span>

              <span
                className={`rounded px-2 py-0.5 text-xs ${
                  c.active ? 'bg-green-50 text-green-700' : 'bg-gray-100 text-gray-600'
                }`}
              >
                {c.active ? 'فعال' : 'غیرفعال'}
              </span>

              {c.active && (
                <button
                  onClick={() => handleDeactivate(c.id)}
                  disabled={busyId === c.id}
                  className="rounded border px-3 py-1 text-xs disabled:opacity-40"
                >
                  غیرفعال کردن
                </button>
              )}
              <button
                onClick={() => handleDelete(c.id)}
                disabled={busyId === c.id}
                className="rounded border px-3 py-1 text-xs text-red-600 disabled:opacity-40"
              >
                حذف
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
