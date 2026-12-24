import { useEffect, useState } from 'react';
import { fetchMe, updateProfile } from '../api/userApi';
import { resendVerificationEmail } from '../api/authApi';
import AccountBanner from '../components/AccountBanner.jsx';
import Seo from '../components/Seo.jsx';

export default function Profile() {
  const [form, setForm] = useState({ firstName: '', lastName: '', email: '', phone: '' });
  const [emailVerified, setEmailVerified] = useState(true);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [saved, setSaved] = useState(false);

  const [resending, setResending] = useState(false);
  const [resendMessage, setResendMessage] = useState('');

  useEffect(() => {
    fetchMe()
      .then((res) => {
        const { firstName, lastName, email, phone, emailVerified } = res.data;
        setForm({ firstName, lastName, email, phone: phone ?? '' });
        setEmailVerified(emailVerified);
      })
      .catch(() => setError('دریافت اطلاعات حساب کاربری با خطا مواجه شد.'))
      .finally(() => setLoading(false));
  }, []);

  async function handleResend() {
    setResendMessage('');
    setResending(true);
    try {
      await resendVerificationEmail();
      setResendMessage('ایمیل تایید دوباره ارسال شد. صندوق ورودی (و اسپم) را بررسی کنید.');
    } catch (err) {
      setResendMessage(err.response?.data?.message || 'ارسال ایمیل با خطا مواجه شد.');
    } finally {
      setResending(false);
    }
  }

  function handleChange(e) {
    setSaved(false);
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setSaving(true);
    try {
      await updateProfile(form);
      setSaved(true);
    } catch (err) {
      setError(err.response?.data?.message || 'ذخیره تغییرات با خطا مواجه شد.');
    } finally {
      setSaving(false);
    }
  }

  return (
    <div>
      <Seo title="حساب کاربری" path="/profile" noindex />
      <AccountBanner title="حساب کاربری" subtitle="اطلاعات و تنظیمات حساب شما" />

      <div className="mx-auto max-w-md px-4 py-10 md:py-14">
        {loading ? (
          <p className="text-sm text-stone-400">در حال بارگذاری...</p>
        ) : (
          <>
            {!emailVerified && (
              <div className="mb-5 rounded-2xl border border-amber-200 bg-amber-50 p-4">
                <p className="text-sm text-amber-800">ایمیل شما هنوز تایید نشده است.</p>
                <button
                  onClick={handleResend}
                  disabled={resending}
                  className="mt-2.5 rounded-full bg-amber-800 px-4 py-1.5 text-xs font-medium text-white transition hover:bg-amber-900 disabled:opacity-50"
                >
                  {resending ? 'در حال ارسال...' : 'ارسال دوباره ایمیل تایید'}
                </button>
                {resendMessage && <p className="mt-2 text-xs text-amber-800">{resendMessage}</p>}
              </div>
            )}

            {error && (
              <p className="mb-4 rounded-xl bg-red-50 p-3 text-sm text-red-700">{error}</p>
            )}
            {saved && (
              <p className="mb-4 rounded-xl bg-emerald-50 p-3 text-sm text-emerald-700">
                تغییرات با موفقیت ذخیره شد.
              </p>
            )}

            <form
              onSubmit={handleSubmit}
              className="space-y-4 rounded-2xl bg-white/90 p-6 shadow-[0_2px_24px_rgba(42,35,28,0.05)]"
            >
              <div>
                <label className="mb-1.5 block text-sm font-medium text-stone-700">نام</label>
                <input name="firstName" value={form.firstName} onChange={handleChange} className="input-soft" />
              </div>
              <div>
                <label className="mb-1.5 block text-sm font-medium text-stone-700">نام خانوادگی</label>
                <input name="lastName" value={form.lastName} onChange={handleChange} className="input-soft" />
              </div>
              <div>
                <label className="mb-1.5 block text-sm font-medium text-stone-700">ایمیل</label>
                <input type="email" name="email" value={form.email} onChange={handleChange} className="input-soft" />
              </div>
              <div>
                <label className="mb-1.5 block text-sm font-medium text-stone-700">شماره تماس</label>
                <input name="phone" value={form.phone} onChange={handleChange} className="input-soft" />
              </div>

              <button type="submit" disabled={saving} className="btn-primary w-full disabled:opacity-50">
                {saving ? 'در حال ذخیره...' : 'ذخیره تغییرات'}
              </button>
            </form>
          </>
        )}
      </div>
    </div>
  );
}
