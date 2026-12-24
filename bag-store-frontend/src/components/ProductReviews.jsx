import { useEffect, useMemo, useState } from 'react';
import { fetchProductReviews, createReview } from '../api/reviewApi';
import { useAuth } from '../context/AuthContext.jsx';
import { formatDate } from '../utils/format';

function Stars({ value, size = 'text-sm' }) {
  return (
    <span className={`text-[#c4a574] ${size}`} aria-hidden="true">
      {'★'.repeat(value)}
      <span className="text-stone-300">{'★'.repeat(5 - value)}</span>
    </span>
  );
}

// Small clickable 1–5 star picker for the review form, instead of a
// plain <select> — it's what people expect from a rating field.
function StarPicker({ value, onChange }) {
  return (
    <div className="flex items-center gap-1" role="radiogroup" aria-label="امتیاز">
      {[1, 2, 3, 4, 5].map((n) => (
        <button
          key={n}
          type="button"
          role="radio"
          aria-checked={value === n}
          onClick={() => onChange(n)}
          className="p-0.5 text-2xl leading-none transition"
          style={{ color: n <= value ? '#c4a574' : '#e7e0d4' }}
        >
          ★
        </button>
      ))}
    </div>
  );
}

export default function ProductReviews({ productId }) {
  const { isAuthenticated } = useAuth();

  const [reviews, setReviews] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');

  const [form, setForm] = useState({ rating: 5, title: '', comment: '' });
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState('');
  const [submitted, setSubmitted] = useState(false);

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [productId]);

  async function load() {
    setLoading(true);
    setLoadError('');
    try {
      const res = await fetchProductReviews(productId, { size: 20, sort: 'createdAt,desc' });
      setReviews(res.data.content);
    } catch {
      setLoadError('دریافت نظرات با خطا مواجه شد.');
    } finally {
      setLoading(false);
    }
  }

  const average = useMemo(() => {
    if (reviews.length === 0) return 0;
    return reviews.reduce((sum, r) => sum + r.rating, 0) / reviews.length;
  }, [reviews]);

  async function handleSubmit(e) {
    e.preventDefault();
    setSubmitError('');
    setSubmitting(true);
    try {
      await createReview({ productId, ...form });
      setForm({ rating: 5, title: '', comment: '' });
      setSubmitted(true);
      // Newly-submitted reviews start out unapproved (see
      // Review.approved / AdminReviewController) - reloading the list
      // right away won't show it yet, which is expected, not a bug.
    } catch (err) {
      setSubmitError(err.response?.data?.message || 'ثبت نظر با خطا مواجه شد.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section className="mt-14 border-t border-stone-200 pt-10">
      <div className="mb-8 flex flex-wrap items-center justify-between gap-4">
        <h2 className="section-title !text-xl">نظرات کاربران</h2>
        {reviews.length > 0 && (
          <div className="flex items-center gap-2">
            <span className="text-2xl font-semibold text-[#2a231c]">
              {average.toFixed(1)}
            </span>
            <div>
              <Stars value={Math.round(average)} />
              <p className="text-xs text-stone-400">{reviews.length} نظر</p>
            </div>
          </div>
        )}
      </div>

      {loading && <p className="text-sm text-stone-400">در حال بارگذاری نظرات...</p>}
      {loadError && <p className="text-sm text-red-700">{loadError}</p>}

      {!loading && !loadError && reviews.length === 0 && (
        <p className="rounded-2xl border border-dashed border-stone-300 bg-white/60 p-6 text-center text-sm text-stone-500">
          هنوز نظری برای این محصول ثبت نشده — اولین نفری باشید که نظر می‌دهد.
        </p>
      )}

      {reviews.length > 0 && (
        <div className="grid gap-4 sm:grid-cols-2">
          {reviews.map((r) => (
            <div
              key={r.id}
              className="rounded-2xl bg-white/90 p-5 shadow-[0_2px_20px_rgba(42,35,28,0.04)]"
            >
              <div className="flex items-center justify-between">
                <span className="text-sm font-medium text-stone-800">{r.userFullName}</span>
                <Stars value={r.rating} />
              </div>
              {r.title && (
                <p className="mt-2 text-sm font-semibold text-stone-900">{r.title}</p>
              )}
              <p className="mt-1.5 text-sm leading-relaxed text-stone-600">{r.comment}</p>
              <p className="mt-3 text-xs text-stone-400">{formatDate(r.createdAt)}</p>
            </div>
          ))}
        </div>
      )}

      <div className="mt-8 rounded-2xl border border-stone-200/80 bg-white/70 p-6">
        <h3 className="mb-4 text-sm font-semibold text-stone-800">ثبت نظر شما</h3>

        {!isAuthenticated ? (
          <p className="text-sm text-stone-500">
            برای ثبت نظر ابتدا{' '}
            <a href="/login" className="font-medium text-[#2a231c] underline">
              وارد حساب کاربری
            </a>{' '}
            خود شوید.
          </p>
        ) : (
          <form onSubmit={handleSubmit} className="space-y-4">
            {submitError && (
              <p className="rounded-xl bg-red-50 p-3 text-sm text-red-700">{submitError}</p>
            )}
            {submitted && (
              <p className="rounded-xl bg-emerald-50 p-3 text-sm text-emerald-700">
                نظر شما ثبت شد و پس از تأیید نمایش داده می‌شود.
              </p>
            )}

            <div>
              <label className="mb-1.5 block text-sm font-medium text-stone-700">امتیاز</label>
              <StarPicker
                value={form.rating}
                onChange={(rating) => setForm({ ...form, rating })}
              />
            </div>

            <input
              placeholder="عنوان (اختیاری)"
              value={form.title}
              onChange={(e) => setForm({ ...form, title: e.target.value })}
              className="input-soft"
            />

            <textarea
              placeholder="نظر شما درباره این محصول..."
              value={form.comment}
              onChange={(e) => setForm({ ...form, comment: e.target.value })}
              required
              rows={3}
              className="input-soft resize-none"
            />

            <button
              type="submit"
              disabled={submitting}
              className="btn-primary disabled:opacity-50"
            >
              {submitting ? 'در حال ارسال...' : 'ثبت نظر'}
            </button>
          </form>
        )}
      </div>
    </section>
  );
}
