import { useState } from 'react';
import { useLocation, useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import loginHero from '../assets/auth/login-hero.jpg';
import Seo from '../components/Seo.jsx';

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const from = location.state?.from?.pathname || '/';

  const [form, setForm] = useState({ email: '', password: '' });
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await login(form);
      navigate(from, { replace: true });
    } catch (err) {
      setError(
        err.response?.data?.message || 'ورود ناموفق بود. ایمیل و رمز عبور را بررسی کنید.'
      );
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="grid min-h-[calc(100vh-4rem)] lg:grid-cols-2">
      <Seo title="ورود به حساب" path="/login" noindex />
      {/* فرم ورود — اول در DOM تا در چیدمان راست‌به‌چپ، ستون راست باشد */}
      <div className="flex items-center justify-center px-4 py-12 sm:px-8">
        <div className="w-full max-w-sm">
          <div className="mb-8 text-center lg:text-right">
            <h1 className="text-2xl font-semibold text-[#2a231c]">ورود به حساب</h1>
            <p className="mt-2 text-sm text-stone-500">به کیف مقدم خوش آمدید</p>
          </div>

          {error && (
            <p className="mb-4 rounded-xl bg-red-50 p-3 text-sm text-red-700">
              {error}
            </p>
          )}

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="mb-1.5 block text-sm font-medium text-stone-700">ایمیل</label>
              <input
                type="email"
                name="email"
                placeholder="example@email.com"
                value={form.email}
                onChange={handleChange}
                required
                className="input-soft"
              />
            </div>
            <div>
              <label className="mb-1.5 block text-sm font-medium text-stone-700">رمز عبور</label>
              <input
                type="password"
                name="password"
                placeholder="••••••••"
                value={form.password}
                onChange={handleChange}
                required
                className="input-soft"
              />
            </div>
            <div className="text-left">
              <Link to="/forgot-password" className="text-xs text-stone-500 hover:text-stone-800">
                رمز عبور را فراموش کرده‌اید؟
              </Link>
            </div>
            <button
              type="submit"
              disabled={submitting}
              className="btn-primary w-full disabled:opacity-50"
            >
              {submitting ? 'در حال ورود...' : 'ورود'}
            </button>
          </form>

          <p className="mt-6 text-center text-sm text-stone-500">
            حساب کاربری ندارید؟{' '}
            <Link to="/register" className="font-medium text-[#2a231c] hover:underline">
              ثبت‌نام
            </Link>
          </p>
        </div>
      </div>

      {/* تصویر — فقط در صفحه‌های بزرگ دیده می‌شود. نگاه مدل به سمت راست
          است (یعنی به سمت فرم)، برای همین عکس در ستون چپ قرار گرفته. */}
      <div className="relative hidden overflow-hidden lg:block">
        <img
          src={loginHero}
          alt="مدل با کیف چرمی قهوه‌ای کیف مقدم"
          className="h-full w-full object-cover"
        />
        <div
          className="absolute inset-0"
          style={{
            background:
              'linear-gradient(0deg, rgba(42,35,28,0.55) 0%, rgba(42,35,28,0.05) 35%, transparent 60%)',
          }}
          aria-hidden="true"
        />
        <div className="absolute inset-x-0 bottom-0 p-10">
          <p className="text-2xl font-semibold text-[#faf6f0]">کیف مقدم</p>
          <p className="mt-2 max-w-xs text-sm leading-7 text-[#f0e9de]/90">
            کیف‌هایی که همراه روزمرگی‌هاتون می‌شن؛ ساده، بادوام و بی‌زمان.
          </p>
        </div>
      </div>
    </div>
  );
}
