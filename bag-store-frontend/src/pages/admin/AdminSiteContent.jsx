import { useEffect, useState } from 'react';
import AdminNav from '../../components/admin/AdminNav.jsx';
import {
  fetchAdminSiteContent,
  updateAdminSiteContent,
} from '../../api/adminSiteContentApi';

const PAGES = [
  { key: 'about-us', label: 'درباره ما' },
  { key: 'contact-us', label: 'ارتباط با ما' },
  { key: 'return-policy', label: 'قوانین بازگشت کالا' },
];

export default function AdminSiteContent() {
  const [activeKey, setActiveKey] = useState(PAGES[0].key);
  const [form, setForm] = useState({ title: '', body: '' });
  const [updatedAt, setUpdatedAt] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [saved, setSaved] = useState(false);

  useEffect(() => {
    setLoading(true);
    setError('');
    setSaved(false);
    fetchAdminSiteContent(activeKey)
      .then((res) => {
        setForm({ title: res.data.title || '', body: res.data.body || '' });
        setUpdatedAt(res.data.updatedAt || null);
      })
      .catch(() => setError('دریافت محتوای صفحه با خطا مواجه شد.'))
      .finally(() => setLoading(false));
  }, [activeKey]);

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setSaved(false);
    setSaving(true);
    try {
      const res = await updateAdminSiteContent(activeKey, form);
      setUpdatedAt(res.data.updatedAt || null);
      setSaved(true);
    } catch (err) {
      setError(err.response?.data?.message || 'ذخیره‌سازی با خطا مواجه شد.');
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="mx-auto max-w-3xl px-4 py-8">
      <AdminNav />

      <h1 className="mb-4 text-xl font-semibold">صفحات ثابت سایت</h1>

      <div className="mb-5 flex flex-wrap gap-2">
        {PAGES.map((p) => (
          <button
            key={p.key}
            type="button"
            onClick={() => setActiveKey(p.key)}
            className={`rounded px-3 py-1.5 text-sm ${
              activeKey === p.key
                ? 'bg-gray-900 text-white'
                : 'text-gray-700 hover:bg-gray-100'
            }`}
          >
            {p.label}
          </button>
        ))}
      </div>

      {error && (
        <p className="mb-3 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
      )}
      {saved && (
        <p className="mb-3 rounded bg-green-50 p-2 text-sm text-green-700">
          ذخیره شد.
        </p>
      )}

      {loading ? (
        <p className="text-gray-500">در حال بارگذاری...</p>
      ) : (
        <form onSubmit={handleSubmit} className="rounded border bg-white p-4">
          <label className="mb-3 block text-sm">
            <span className="mb-1 block text-gray-600">عنوان صفحه</span>
            <input
              value={form.title}
              onChange={(e) => setForm((p) => ({ ...p, title: e.target.value }))}
              required
              className="w-full rounded border px-3 py-2"
            />
          </label>

          <label className="mb-1 block text-sm">
            <span className="mb-1 block text-gray-600">متن صفحه</span>
            <textarea
              value={form.body}
              onChange={(e) => setForm((p) => ({ ...p, body: e.target.value }))}
              required
              rows={12}
              dir="rtl"
              className="w-full rounded border px-3 py-2 font-mono text-xs leading-6"
            />
          </label>
          <p className="mb-4 text-xs text-gray-400">
            هر پاراگراف را با یک خط خالی از پاراگراف بعدی جدا کنید. برای زیرعنوان،
            خط را با <code className="rounded bg-gray-100 px-1">##</code> شروع کنید
            (مثال: <code className="rounded bg-gray-100 px-1">## مهلت بازگشت کالا</code>).
          </p>

          {updatedAt && (
            <p className="mb-3 text-xs text-gray-400">
              آخرین ویرایش: {new Date(updatedAt).toLocaleString('fa-IR')}
            </p>
          )}

          <button
            type="submit"
            disabled={saving}
            className="w-full rounded bg-gray-900 py-2 text-white disabled:opacity-50"
          >
            {saving ? 'در حال ذخیره...' : 'ذخیره تغییرات'}
          </button>
        </form>
      )}
    </div>
  );
}
