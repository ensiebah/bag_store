import { useEffect, useState } from 'react';
import AdminNav from '../../components/admin/AdminNav.jsx';
import { fetchPendingReviews, approveReview, rejectReview } from '../../api/adminReviewApi';
import { formatDate } from '../../utils/format';

export default function AdminReviews() {
  const [reviews, setReviews] = useState([]);
  const [loading, setLoading] = useState(true);
  const [busyId, setBusyId] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    load();
  }, []);

  function load() {
    setLoading(true);
    fetchPendingReviews()
      .then((res) => setReviews(res.data.content))
      .catch(() => setError('دریافت نظرات با خطا مواجه شد.'))
      .finally(() => setLoading(false));
  }

  async function handleApprove(id) {
    setBusyId(id);
    try {
      await approveReview(id);
      setReviews((prev) => prev.filter((r) => r.id !== id));
    } catch {
      setError('تایید نظر با خطا مواجه شد.');
    } finally {
      setBusyId(null);
    }
  }

  async function handleReject(id) {
    setBusyId(id);
    try {
      await rejectReview(id);
      setReviews((prev) => prev.filter((r) => r.id !== id));
    } catch {
      setError('رد نظر با خطا مواجه شد.');
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="mx-auto max-w-4xl px-4 py-8">
      <AdminNav />
      <h1 className="mb-4 text-xl font-semibold">نظرات در انتظار تایید</h1>

      {error && (
        <p className="mb-3 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
      )}

      {loading ? (
        <p className="text-gray-500">در حال بارگذاری...</p>
      ) : reviews.length === 0 ? (
        <p className="rounded border bg-white p-6 text-center text-gray-500">
          نظر در انتظار تاییدی وجود ندارد.
        </p>
      ) : (
        <div className="space-y-3">
          {reviews.map((review) => (
            <div key={review.id} className="rounded border bg-white p-4">
              <div className="flex items-center justify-between">
                <span className="font-medium">{review.userFullName}</span>
                <span className="text-sm text-amber-600">
                  {'★'.repeat(review.rating)}
                  {'☆'.repeat(5 - review.rating)}
                </span>
              </div>
              {review.title && <p className="mt-1 font-medium">{review.title}</p>}
              <p className="mt-1 text-sm text-gray-700">{review.comment}</p>
              <p className="mt-1 text-xs text-gray-400">{formatDate(review.createdAt)}</p>

              <div className="mt-3 flex gap-2">
                <button
                  onClick={() => handleApprove(review.id)}
                  disabled={busyId === review.id}
                  className="rounded bg-green-700 px-3 py-1 text-sm text-white disabled:opacity-50"
                >
                  تایید
                </button>
                <button
                  onClick={() => handleReject(review.id)}
                  disabled={busyId === review.id}
                  className="rounded bg-red-700 px-3 py-1 text-sm text-white disabled:opacity-50"
                >
                  رد
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
