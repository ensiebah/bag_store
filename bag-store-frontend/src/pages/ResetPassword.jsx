import { useState } from 'react';
import { useSearchParams, useNavigate, Link } from 'react-router-dom';
import { resetPassword } from '../api/authApi';
import Seo from '../components/Seo.jsx';

export default function ResetPassword() {
  const [searchParams] = useSearchParams();
  const token = searchParams.get('token');
  const navigate = useNavigate();

  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [done, setDone] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');

    if (newPassword !== confirmPassword) {
      setError('رمز عبور و تکرار آن یکسان نیستند.');
      return;
    }

    setSubmitting(true);
    try {
      await resetPassword({ token, newPassword });
      setDone(true);
      setTimeout(() => navigate('/login', { replace: true }), 2000);
    } catch (err) {
      setError(
        err.response?.data?.message ||
          'بازنشانی رمز عبور با خطا مواجه شد. ممکن است لینک منقضی شده باشد.'
      );
    } finally {
      setSubmitting(false);
    }
  }

  if (!token) {
    return (
      <div className="mx-auto mt-16 max-w-sm rounded border bg-white p-6 text-center">
        <p className="text-sm text-red-700">لینک بازیابی نامعتبر است.</p>
        <Link to="/forgot-password" className="mt-3 inline-block underline">
          درخواست لینک جدید
        </Link>
      </div>
    );
  }

  return (
    <div className="mx-auto mt-16 max-w-sm rounded border bg-white p-6">
      <Seo title="تنظیم رمز عبور جدید" path="/reset-password" noindex />
      <h1 className="mb-4 text-xl font-semibold">تنظیم رمز عبور جدید</h1>

      {done ? (
        <p className="rounded bg-green-50 p-3 text-sm text-green-700">
          رمز عبور با موفقیت تغییر کرد. در حال انتقال به صفحه ورود...
        </p>
      ) : (
        <>
          {error && (
            <p className="mb-3 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
          )}
          <form onSubmit={handleSubmit} className="space-y-3">
            <input
              type="password"
              value={newPassword}
              onChange={(e) => setNewPassword(e.target.value)}
              placeholder="رمز عبور جدید (حداقل ۸ کاراکتر)"
              required
              minLength={8}
              className="w-full rounded border px-3 py-2"
            />
            <input
              type="password"
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              placeholder="تکرار رمز عبور جدید"
              required
              minLength={8}
              className="w-full rounded border px-3 py-2"
            />
            <button
              type="submit"
              disabled={submitting}
              className="w-full rounded bg-gray-900 py-2 text-white disabled:opacity-50"
            >
              {submitting ? 'در حال ثبت...' : 'تغییر رمز عبور'}
            </button>
          </form>
        </>
      )}
    </div>
  );
}
