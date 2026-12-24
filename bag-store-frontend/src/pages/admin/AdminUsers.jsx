import { useEffect, useState } from 'react';
import AdminNav from '../../components/admin/AdminNav.jsx';
import { useAuth } from '../../context/AuthContext.jsx';
import { fetchUsers, enableUser, disableUser, changeUserRole } from '../../api/adminUserApi';
import { formatDate } from '../../utils/format';

export default function AdminUsers() {
  const { user: currentUser } = useAuth();
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState(null);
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
      const res = await fetchUsers({ page, size: 20 });
      setUsers(res.data.content);
      setTotalPages(res.data.totalPages);
    } catch (err) {
      setError('دریافت لیست کاربران با خطا مواجه شد.');
    } finally {
      setLoading(false);
    }
  }

  async function handleRoleToggle(u) {
    const nextRole = u.role === 'ADMIN' ? 'USER' : 'ADMIN';
    const confirmMsg =
      nextRole === 'ADMIN'
        ? `${u.firstName} ${u.lastName} به ادمین تبدیل بشه؟ این کاربر بعد از خروج و ورود دوباره، دسترسی کامل مدیریتی پیدا می‌کنه.`
        : `دسترسی ادمین از ${u.firstName} ${u.lastName} گرفته بشه؟`;
    if (!window.confirm(confirmMsg)) return;

    setError('');
    setBusyId(u.id);
    try {
      await changeUserRole(u.id, nextRole);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'تغییر نقش با خطا مواجه شد.');
    } finally {
      setBusyId(null);
    }
  }

  async function handleEnabledToggle(u) {
    setError('');
    setBusyId(u.id);
    try {
      if (u.enabled) {
        await disableUser(u.id);
      } else {
        await enableUser(u.id);
      }
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'تغییر وضعیت با خطا مواجه شد.');
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="mx-auto max-w-5xl px-4 py-8">
      <h1 className="mb-1 text-xl font-semibold">پنل مدیریت</h1>
      <AdminNav />

      <h2 className="mb-3 text-lg font-medium">کاربران</h2>

      {error && (
        <p className="mb-4 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
      )}

      {loading ? (
        <p className="text-gray-500">در حال بارگذاری...</p>
      ) : users.length === 0 ? (
        <p className="text-gray-500">کاربری پیدا نشد.</p>
      ) : (
        <div className="divide-y rounded border bg-white">
          {users.map((u) => {
            const isSelf = u.id === currentUser?.id;
            return (
              <div key={u.id} className="flex flex-wrap items-center gap-3 p-3">
                <div className="min-w-[180px] flex-1">
                  <p className="font-medium">
                    {u.firstName} {u.lastName}
                    {isSelf && <span className="mr-2 text-xs text-gray-400">(خودت)</span>}
                  </p>
                  <p className="text-xs text-gray-500">{u.email}</p>
                </div>

                <span className="text-xs text-gray-400">عضویت: {formatDate(u.createdAt)}</span>

                <span
                  className={`rounded px-2 py-0.5 text-xs ${
                    u.role === 'ADMIN' ? 'bg-gray-900 text-white' : 'bg-gray-100 text-gray-700'
                  }`}
                >
                  {u.role === 'ADMIN' ? 'ادمین' : 'کاربر عادی'}
                </span>

                <span
                  className={`rounded px-2 py-0.5 text-xs ${
                    u.enabled ? 'bg-green-50 text-green-700' : 'bg-red-50 text-red-700'
                  }`}
                >
                  {u.enabled ? 'فعال' : 'مسدود'}
                </span>

                <button
                  onClick={() => handleRoleToggle(u)}
                  disabled={busyId === u.id || isSelf}
                  title={isSelf ? 'نمی‌تونی نقش خودت رو تغییر بدی' : undefined}
                  className="rounded border px-3 py-1 text-xs disabled:opacity-40"
                >
                  {u.role === 'ADMIN' ? 'حذف دسترسی ادمین' : 'تبدیل به ادمین'}
                </button>

                <button
                  onClick={() => handleEnabledToggle(u)}
                  disabled={busyId === u.id || isSelf}
                  title={isSelf ? 'نمی‌تونی خودت رو مسدود کنی' : undefined}
                  className="rounded border px-3 py-1 text-xs text-red-600 disabled:opacity-40"
                >
                  {u.enabled ? 'مسدود کردن' : 'فعال کردن'}
                </button>
              </div>
            );
          })}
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
