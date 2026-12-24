import { useState } from 'react';
import { useSearchParams, useNavigate, Link } from 'react-router-dom';
import { confirmPaymentCallback } from '../api/paymentApi';
import { useCart } from '../context/CartContext.jsx';
import Seo from '../components/Seo.jsx';

/**
 * This page stands in for a real bank/payment-gateway page. In
 * production, MockPaymentGateway.java would be swapped for a real
 * gateway integration, and the user would never see this screen -
 * they'd be on the bank's own site. Here, we just show two buttons
 * that call the exact same callback endpoint a real gateway would.
 */
export default function PaymentMock() {
  const [searchParams] = useSearchParams();
  const authority = searchParams.get('authority');
  const navigate = useNavigate();
  const { refresh: refreshCart } = useCart();

  const [processing, setProcessing] = useState(false);
  const [error, setError] = useState('');

  async function handleResult(succeeded) {
    setError('');
    setProcessing(true);

    try {
      const res = await confirmPaymentCallback({
        authority,
        status: succeeded ? undefined : 'CANCELLED',
      });

      // The cart only actually empties on the backend once payment
      // succeeds (see PaymentService.verifyPayment) - refresh our local
      // copy so the navbar item count and Cart page reflect that.
      await refreshCart();

      navigate(`/orders/${res.data.orderId}`, {
        replace: true,
        state: { paymentJustCompleted: succeeded },
      });
    } catch (err) {
      setError(err.response?.data?.message || 'تأیید پرداخت با خطا مواجه شد.');
      setProcessing(false);
    }
  }

  if (!authority) {
    return (
      <div className="mx-auto max-w-md px-4 py-16 text-center text-red-700">
        کد پیگیری پرداخت پیدا نشد.
        <div className="mt-3">
          <Link to="/" className="underline">
            بازگشت به فروشگاه
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="mx-auto mt-16 max-w-sm rounded border bg-white p-6 text-center">
      <Seo title="پرداخت" path="/payment/mock" noindex />
      <h1 className="mb-1 text-lg font-semibold">درگاه پرداخت آزمایشی</h1>
      <p className="mb-6 text-sm text-gray-500">کد پیگیری: {authority}</p>

      {error && (
        <p className="mb-4 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
      )}

      <div className="space-y-2">
        <button
          onClick={() => handleResult(true)}
          disabled={processing}
          className="w-full rounded bg-green-600 py-2 text-white disabled:opacity-50"
        >
          {processing ? 'در حال بررسی...' : 'شبیه‌سازی پرداخت موفق'}
        </button>
        <button
          onClick={() => handleResult(false)}
          disabled={processing}
          className="w-full rounded border border-red-600 py-2 text-red-600 disabled:opacity-50"
        >
          شبیه‌سازی انصراف از پرداخت
        </button>
      </div>
    </div>
  );
}
