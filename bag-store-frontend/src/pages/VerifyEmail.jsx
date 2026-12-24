import { useEffect, useState } from 'react';
import { useSearchParams, Link } from 'react-router-dom';
import { verifyEmail } from '../api/authApi';
import Seo from '../components/Seo.jsx';

export default function VerifyEmail() {
  const [searchParams] = useSearchParams();
  const token = searchParams.get('token');

  const [status, setStatus] = useState('loading'); // loading | success | error
  const [message, setMessage] = useState('');

  useEffect(() => {
    if (!token) {
      setStatus('error');
      setMessage('لینک تایید نامعتبر است.');
      return;
    }
    verifyEmail(token)
      .then(() => setStatus('success'))
      .catch((err) => {
        setStatus('error');
        setMessage(
          err.response?.data?.message || 'تایید ایمیل با خطا مواجه شد. ممکن است لینک منقضی شده باشد.'
        );
      });
  }, [token]);

  return (
    <div className="mx-auto mt-16 max-w-sm rounded border bg-white p-6 text-center">
      <Seo title="تایید ایمیل" path="/verify-email" noindex />
      {status === 'loading' && <p className="text-gray-500">در حال بررسی لینک...</p>}

      {status === 'success' && (
        <>
          <p className="rounded bg-green-50 p-3 text-sm text-green-700">
            ایمیل شما با موفقیت تایید شد.
          </p>
          <Link to="/" className="mt-4 inline-block underline">
            بازگشت به فروشگاه
          </Link>
        </>
      )}

      {status === 'error' && (
        <>
          <p className="rounded bg-red-50 p-3 text-sm text-red-700">{message}</p>
          <Link to="/profile" className="mt-4 inline-block underline">
            رفتن به حساب کاربری برای ارسال دوباره ایمیل
          </Link>
        </>
      )}
    </div>
  );
}
