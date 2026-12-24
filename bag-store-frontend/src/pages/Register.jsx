import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import registerHero from '../assets/auth/register-hero.png';
import Seo from '../components/Seo.jsx';

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    password: '',
  });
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
      await register(form);
      navigate('/', { replace: true });
    } catch (err) {
      setError(
        err.response?.data?.message || 'ثبت‌نام ناموفق بود. اطلاعات واردشده را بررسی کنید.'
      );
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="grid min-h-[calc(100vh-4rem)] lg:grid-cols-2">
      <Seo title="ثبت‌نام" path="/register" noindex />
      {/* فرم ثبت‌نام — اول در DOM تا در چیدمان راست‌به‌چپ، ستون راست باشد
          (همان الگوی Login.jsx) */}
      <div className="flex items-center justify-center px-4 py-12 sm:px-8">
        <div className="w-full max-w-sm">
          <div className="mb-8 text-center lg:text-right">
            <h1 className="text-2xl font-semibold text-[#2a231c]">ساخت حساب کاربری</h1>
            <p className="mt-2 text-sm text-stone-500">به خانواده کیف مقدم بپیوندید</p>
          </div>

          {error && (
            <p className="mb-4 rounded-xl bg-red-50 p-3 text-sm text-red-700">
              {error}
            </p>
          )}

          <form onSubmit={handleSubmit} className="space-y-4">
            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="mb-1.5 block text-sm font-medium text-stone-700">نام</label>
                <input
                  name="firstName"
                  placeholder="نام"
                  value={form.firstName}
                  onChange={handleChange}
                  required
                  className="input-soft"
                />
              </div>
              <div>
                <label className="mb-1.5 block text-sm font-medium text-stone-700">نام خانوادگی</label>
                <input
                  name="lastName"
                  placeholder="نام خانوادگی"
                  value={form.lastName}
                  onChange={handleChange}
                  required
                  className="input-soft"
                />
              </div>
            </div>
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
              <label className="mb-1.5 block text-sm font-medium text-stone-700">شماره تماس (اختیاری)</label>
              <input
                name="phone"
                placeholder="۰۹۱۲۳۴۵۶۷۸۹"
                value={form.phone}
                onChange={handleChange}
                className="input-soft"
              />
            </div>
            <div>
              <label className="mb-1.5 block text-sm font-medium text-stone-700">رمز عبور</label>
              <input
                type="password"
                name="password"
                placeholder="حداقل ۸ کاراکتر"
                value={form.password}
                onChange={handleChange}
                required
                minLength={8}
                className="input-soft"
              />
            </div>
            <button
              type="submit"
              disabled={submitting}
              className="btn-primary w-full disabled:opacity-50"
            >
              {submitting ? 'در حال ساخت حساب...' : 'ثبت‌نام'}
            </button>
          </form>

          <p className="mt-6 text-center text-sm text-stone-500">
            قبلاً ثبت‌نام کرده‌اید؟{' '}
            <Link to="/login" className="font-medium text-[#2a231c] hover:underline">
              ورود
            </Link>
          </p>
        </div>
      </div>

      {/* تصویر — فقط در صفحه‌های بزرگ دیده می‌شود، دقیقاً هم‌الگو با
          Login.jsx (ستون چپ). */}
      <div className="relative hidden overflow-hidden lg:block">
        <img
          src={registerHero}
          alt="مدل با کیف چرمی کاراملی کیف مقدم"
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
            به جمع مشتریان کیف مقدم بپیوندید و از تخفیف‌ها و مجموعه‌های تازه زودتر باخبر شوید.
          </p>
        </div>
      </div>
    </div>
  );
}
