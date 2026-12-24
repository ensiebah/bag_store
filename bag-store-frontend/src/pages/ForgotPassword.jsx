import { useState } from 'react';
import { Link } from 'react-router-dom';
import { forgotPassword } from '../api/authApi';
import Seo from '../components/Seo.jsx';

export default function ForgotPassword() {
  const [email, setEmail] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [done, setDone] = useState(false);
  const [error, setError] = useState('');

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await forgotPassword(email);
      // Backend always returns success here, whether or not the
      // email exists - so this message is genuinely accurate, not
      // just "hiding" a failure from the user.
      setDone(true);
    } catch (err) {
      setError(err.response?.data?.message || 'ارسال درخواست با خطا مواجه شد.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="mx-auto mt-16 max-w-sm rounded border bg-white p-6">
      <Seo title="فراموشی رمز عبور" path="/forgot-password" noindex />
      <h1 className="mb-4 text-xl font-semibold">فراموشی رمز عبور</h1>

      {done ? (
        <p className="rounded bg-green-50 p-3 text-sm text-green-700">
          اگر این ایمیل در سیستم ثبت شده باشد، لینک بازیابی رمز عبور براش ارسال شد.
          صندوق ایمیل (و پوشه اسپم) خود را بررسی کنید.
        </p>
      ) : (
        <>
          <p className="mb-3 text-sm text-gray-500">
            ایمیل حساب کاربریتون رو وارد کنید تا لینک بازیابی رمز عبور رو براتون بفرستیم.
          </p>

          {error && (
            <p className="mb-3 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
          )}

          <form onSubmit={handleSubmit} className="space-y-3">
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="ایمیل"
              required
              className="w-full rounded border px-3 py-2"
            />
            <button
              type="submit"
              disabled={submitting}
              className="w-full rounded bg-gray-900 py-2 text-white disabled:opacity-50"
            >
              {submitting ? 'در حال ارسال...' : 'ارسال لینک بازیابی'}
            </button>
          </form>
        </>
      )}

      <p className="mt-4 text-sm">
        <Link to="/login" className="underline">بازگشت به ورود</Link>
      </p>
    </div>
  );
}
