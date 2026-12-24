import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Seo from '../components/Seo.jsx';
import SiteContentBody from '../components/SiteContentBody.jsx';
import { fetchSiteContent } from '../api/siteContentApi';
import { submitContactForm } from '../api/contactApi';

export default function ContactUs() {
  const [content, setContent] = useState(null);
  const [form, setForm] = useState({ name: '', email: '', message: '' });
  const [submitting, setSubmitting] = useState(false);
  const [done, setDone] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchSiteContent('contact-us')
      .then((res) => setContent(res.data))
      .catch(() => setContent(null));
  }, []);

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await submitContactForm(form);
      setDone(true);
      setForm({ name: '', email: '', message: '' });
    } catch (err) {
      setError(err.response?.data?.message || 'ارسال پیام با خطا مواجه شد.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <>
      <Seo
        title="ارتباط با ما"
        description="راه‌های تماس با فروشگاه کیف مقدم و فرم ارسال پیام."
        path="/contact-us"
      />

      <div className="mx-auto max-w-3xl px-4 py-12 md:px-6 md:py-20">
        <nav className="mb-8 text-sm text-stone-400" aria-label="مسیر صفحه">
          <Link to="/" className="hover:text-stone-700">صفحه اصلی</Link>
          <span className="mx-2">/</span>
          <span className="text-stone-700">ارتباط با ما</span>
        </nav>

        <h1 className="text-3xl font-semibold tracking-tight text-stone-900 md:text-4xl">
          {content?.title || 'ارتباط با ما'}
        </h1>

        <SiteContentBody
          text={content?.body}
          className="mt-5 text-sm leading-7 text-stone-600"
        />

        {done && (
          <p className="mt-8 rounded-xl border border-[#c4a574]/25 bg-[#faf7f2] p-3 text-sm text-stone-700">
            پیام شما ارسال شد. به‌زودی پاسخ می‌دهیم.
          </p>
        )}
        {error && (
          <p className="mt-8 rounded-xl border border-red-200 bg-red-50 p-3 text-sm text-red-700">
            {error}
          </p>
        )}

        <form
          onSubmit={handleSubmit}
          className="mt-8 space-y-3 rounded-2xl border border-[#c4a574]/25 bg-white/70 p-5"
        >
          <input
            name="name"
            placeholder="نام شما"
            value={form.name}
            onChange={handleChange}
            required
            className="input-soft"
          />
          <input
            type="email"
            name="email"
            placeholder="ایمیل شما"
            value={form.email}
            onChange={handleChange}
            required
            className="input-soft"
          />
          <textarea
            name="message"
            placeholder="پیام شما"
            value={form.message}
            onChange={handleChange}
            required
            rows={5}
            className="input-soft resize-none"
          />
          <button type="submit" disabled={submitting} className="btn-primary w-full !py-2.5">
            {submitting ? 'در حال ارسال...' : 'ارسال پیام'}
          </button>
        </form>
      </div>
    </>
  );
}
