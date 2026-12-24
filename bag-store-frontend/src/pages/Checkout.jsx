import { useEffect, useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useCart } from '../context/CartContext.jsx';
import { fetchAddresses, createAddress } from '../api/addressApi';
import { createOrder } from '../api/orderApi';
import { createPayment } from '../api/paymentApi';
import { checkCouponDiscount } from '../api/couponApi';
import { formatPrice, resolveImageUrl } from '../utils/format';
import Seo from '../components/Seo.jsx';

const EMPTY_ADDRESS = {
  title: '',
  province: '',
  city: '',
  address: '',
  postalCode: '',
  buildingNumber: '',
  unit: '',
  defaultAddress: false,
};

export default function Checkout() {
  const navigate = useNavigate();
  const { cart, loading: cartLoading } = useCart();

  const [addresses, setAddresses] = useState([]);
  const [addressesLoading, setAddressesLoading] = useState(true);
  const [selectedAddressId, setSelectedAddressId] = useState(null);

  const [showNewAddressForm, setShowNewAddressForm] = useState(false);
  const [newAddress, setNewAddress] = useState(EMPTY_ADDRESS);

  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const [couponCode, setCouponCode] = useState('');
  const [appliedCoupon, setAppliedCoupon] = useState(null); // { code, discount }
  const [checkingCoupon, setCheckingCoupon] = useState(false);
  const [couponError, setCouponError] = useState('');

  useEffect(() => {
    loadAddresses();
  }, []);

  async function loadAddresses() {
    setAddressesLoading(true);
    try {
      const res = await fetchAddresses();
      setAddresses(res.data);

      const defaultAddr = res.data.find((a) => a.defaultAddress) ?? res.data[0];
      if (defaultAddr) {
        setSelectedAddressId(defaultAddr.id);
      } else {
        // No saved addresses at all - go straight to the "add new" form.
        setShowNewAddressForm(true);
      }
    } catch {
      setError('دریافت آدرس‌ها با خطا مواجه شد.');
    } finally {
      setAddressesLoading(false);
    }
  }

  function handleNewAddressChange(e) {
    const { name, value, type, checked } = e.target;
    setNewAddress({ ...newAddress, [name]: type === 'checkbox' ? checked : value });
  }

  async function handleApplyCoupon(e) {
    e.preventDefault();
    if (!couponCode.trim()) return;
    setCouponError('');
    setCheckingCoupon(true);
    try {
      const res = await checkCouponDiscount(couponCode.trim().toUpperCase(), cart.total);
      setAppliedCoupon({ code: couponCode.trim().toUpperCase(), discount: res.data });
    } catch (err) {
      setAppliedCoupon(null);
      setCouponError(
        err.response?.data?.message || 'این کد تخفیف معتبر نیست یا شرایط استفاده را ندارید.'
      );
    } finally {
      setCheckingCoupon(false);
    }
  }

  function handleRemoveCoupon() {
    setAppliedCoupon(null);
    setCouponCode('');
    setCouponError('');
  }

  async function handlePlaceOrder(e) {
    e.preventDefault();
    setError('');
    setSubmitting(true);

    try {
      let addressId = selectedAddressId;

      // If the user is adding a brand-new address, save it first and
      // use the id we get back - the order needs a real, existing
      // address id, not the raw form fields.
      if (showNewAddressForm) {
        const addressRes = await createAddress(newAddress);
        addressId = addressRes.data.id;
      }

      if (!addressId) {
        setError('لطفاً یک آدرس انتخاب یا اضافه کنید.');
        setSubmitting(false);
        return;
      }

      const orderRes = await createOrder({
        addressId,
        couponCode: appliedCoupon?.code,
      });
      const orderId = orderRes.data.id;

      const paymentRes = await createPayment({ orderId, gateway: 'mock' });

      // paymentUrl points at our own /payment/mock route for the mock
      // gateway (see MockPaymentGateway.java) - for a real gateway this
      // would be an external bank page instead. Either way, a full
      // redirect (not react-router navigate) is the correct move here,
      // since a real gateway genuinely takes the browser to another site.
      window.location.href = paymentRes.data.paymentUrl;
    } catch (err) {
      setError(
        err.response?.data?.message || 'ثبت سفارش با خطا مواجه شد. دوباره تلاش کنید.'
      );
      setSubmitting(false);
    }
  }

  if (cartLoading || addressesLoading) {
    return (
      <div className="flex justify-center py-24">
        <div className="h-8 w-8 animate-spin rounded-full border-2 border-[#a67c52] border-t-transparent" />
      </div>
    );
  }

  if (!cart || cart.items.length === 0) {
    return (
      <div className="mx-auto max-w-3xl px-4 py-10 sm:px-6">
        <div className="flex flex-col items-center rounded-2xl border border-stone-200/80 bg-white px-6 py-16 text-center">
          <p className="text-stone-500">سبد خرید شما خالی است.</p>
          <Link to="/shop" className="btn-primary mt-6 inline-flex">
            مشاهده محصولات
          </Link>
        </div>
      </div>
    );
  }

  const finalTotal = Math.max(0, cart.total - (appliedCoupon?.discount ?? 0));

  return (
    <div className="mx-auto max-w-6xl px-4 py-10 sm:px-6">
      <Seo title="تسویه حساب" path="/checkout" noindex />
      <h1 className="mb-6 text-2xl font-semibold text-stone-900">تسویه حساب</h1>

      {error && (
        <p className="mb-4 rounded-xl bg-red-50 p-3 text-sm text-red-700">{error}</p>
      )}

      <form onSubmit={handlePlaceOrder} className="grid gap-6 lg:grid-cols-3">
        <div className="space-y-6 lg:col-span-2">
          {/* آدرس */}
          <section className="rounded-2xl border border-stone-200/80 bg-white p-6 shadow-[0_2px_16px_rgba(28,25,23,0.03)]">
            <h2 className="mb-4 font-semibold text-stone-900">آدرس ارسال</h2>

            {addresses.length > 0 && (
              <div className="space-y-2.5">
                {addresses.map((addr) => {
                  const selected = !showNewAddressForm && selectedAddressId === addr.id;
                  return (
                    <label
                      key={addr.id}
                      className={`flex cursor-pointer items-start gap-3 rounded-xl border p-4 text-sm transition ${
                        selected
                          ? 'border-[#a67c52] bg-[#faf7f2]'
                          : 'border-stone-200 hover:border-stone-300'
                      }`}
                    >
                      <input
                        type="radio"
                        name="addressId"
                        checked={selected}
                        onChange={() => {
                          setSelectedAddressId(addr.id);
                          setShowNewAddressForm(false);
                        }}
                        className="mt-1 accent-[#a67c52]"
                      />
                      <span>
                        <span className="block font-medium text-stone-900">{addr.title}</span>
                        <span className="mt-0.5 block text-stone-500">
                          {addr.province}، {addr.city}، {addr.address}
                        </span>
                        <span className="block text-stone-400">کد پستی: {addr.postalCode}</span>
                      </span>
                    </label>
                  );
                })}

                <button
                  type="button"
                  onClick={() => setShowNewAddressForm(!showNewAddressForm)}
                  className={`w-full rounded-xl border border-dashed p-3 text-sm transition ${
                    showNewAddressForm
                      ? 'border-[#a67c52] bg-[#faf7f2] text-stone-800'
                      : 'border-stone-300 text-stone-500 hover:border-stone-400 hover:text-stone-700'
                  }`}
                >
                  {showNewAddressForm ? '✓ استفاده از آدرس ذخیره‌شده' : '+ افزودن آدرس جدید'}
                </button>
              </div>
            )}

            {showNewAddressForm && (
              <div className="mt-4 grid grid-cols-1 gap-3 sm:grid-cols-2">
                <input
                  name="title"
                  placeholder="عنوان آدرس (مثلاً: منزل)"
                  value={newAddress.title}
                  onChange={handleNewAddressChange}
                  required
                  className="input-soft sm:col-span-2"
                />
                <input
                  name="province"
                  placeholder="استان"
                  value={newAddress.province}
                  onChange={handleNewAddressChange}
                  required
                  className="input-soft"
                />
                <input
                  name="city"
                  placeholder="شهر"
                  value={newAddress.city}
                  onChange={handleNewAddressChange}
                  required
                  className="input-soft"
                />
                <input
                  name="address"
                  placeholder="آدرس کامل"
                  value={newAddress.address}
                  onChange={handleNewAddressChange}
                  required
                  className="input-soft sm:col-span-2"
                />
                <input
                  name="postalCode"
                  placeholder="کد پستی"
                  value={newAddress.postalCode}
                  onChange={handleNewAddressChange}
                  required
                  className="input-soft"
                />
                <input
                  name="buildingNumber"
                  placeholder="پلاک (اختیاری)"
                  value={newAddress.buildingNumber}
                  onChange={handleNewAddressChange}
                  className="input-soft"
                />
                <input
                  name="unit"
                  placeholder="واحد (اختیاری)"
                  value={newAddress.unit}
                  onChange={handleNewAddressChange}
                  className="input-soft"
                />
                <label className="flex items-center gap-2 text-sm text-stone-600 sm:col-span-2">
                  <input
                    type="checkbox"
                    name="defaultAddress"
                    checked={newAddress.defaultAddress}
                    onChange={handleNewAddressChange}
                    className="accent-[#a67c52]"
                  />
                  این آدرس، آدرس پیش‌فرض من باشد
                </label>
              </div>
            )}
          </section>

          {/* کد تخفیف */}
          <section className="rounded-2xl border border-stone-200/80 bg-white p-6 shadow-[0_2px_16px_rgba(28,25,23,0.03)]">
            <h2 className="mb-4 font-semibold text-stone-900">کد تخفیف</h2>

            {appliedCoupon ? (
              <div className="flex items-center justify-between rounded-xl bg-green-50 p-3 text-sm text-green-800">
                <span>
                  کد <span className="font-mono font-semibold">{appliedCoupon.code}</span> اعمال
                  شد ({formatPrice(appliedCoupon.discount)} تخفیف)
                </span>
                <button
                  type="button"
                  onClick={handleRemoveCoupon}
                  className="text-red-600 underline-offset-2 hover:underline"
                >
                  حذف
                </button>
              </div>
            ) : (
              <div className="flex gap-2">
                <input
                  value={couponCode}
                  onChange={(e) => setCouponCode(e.target.value)}
                  placeholder="کد تخفیف را وارد کنید"
                  className="input-soft flex-1"
                />
                <button
                  type="button"
                  onClick={handleApplyCoupon}
                  disabled={checkingCoupon || !couponCode.trim()}
                  className="btn-secondary shrink-0 disabled:opacity-50"
                >
                  {checkingCoupon ? 'در حال بررسی...' : 'اعمال کد'}
                </button>
              </div>
            )}

            {couponError && <p className="mt-2 text-sm text-red-700">{couponError}</p>}
          </section>
        </div>

        {/* خلاصه سفارش */}
        <div className="lg:col-span-1">
          <div className="sticky top-24 rounded-2xl border border-stone-200/80 bg-white p-6 shadow-[0_2px_16px_rgba(28,25,23,0.03)]">
            <h2 className="mb-4 font-semibold text-stone-900">خلاصه سفارش</h2>

            <div className="max-h-64 space-y-3 overflow-y-auto pl-1">
              {cart.items.map((item) => (
                <div key={item.id} className="flex items-center gap-3 text-sm">
                  <div className="h-12 w-12 shrink-0 overflow-hidden rounded-lg bg-stone-100">
                    {item.productImageUrl && (
                      <img
                        src={resolveImageUrl(item.productImageUrl)}
                        alt={item.productName}
                        className="h-full w-full object-cover"
                      />
                    )}
                  </div>
                  <div className="min-w-0 flex-1">
                    <p className="line-clamp-1 text-stone-800">{item.productName}</p>
                    <p className="text-xs text-stone-400">تعداد: {item.quantity}</p>
                  </div>
                  <span className="shrink-0 text-stone-600">{formatPrice(item.lineTotal)}</span>
                </div>
              ))}
            </div>

            <div className="mt-4 space-y-1.5 border-t border-stone-100 pt-4 text-sm">
              <div className="flex justify-between text-stone-500">
                <span>جمع اقلام</span>
                <span>{formatPrice(cart.total)}</span>
              </div>
              {appliedCoupon && (
                <div className="flex justify-between text-green-700">
                  <span>تخفیف</span>
                  <span>-{formatPrice(appliedCoupon.discount)}</span>
                </div>
              )}
              <div className="flex justify-between border-t border-stone-100 pt-2 text-base font-bold text-stone-900">
                <span>جمع کل تقریبی</span>
                <span>{formatPrice(finalTotal)}</span>
              </div>
              <p className="pt-0.5 text-xs text-stone-400">
                هزینه‌ی ارسال هنگام ثبت نهایی سفارش محاسبه و اضافه می‌شود.
              </p>
            </div>

            <button
              type="submit"
              disabled={submitting}
              className="btn-primary mt-5 w-full disabled:opacity-50"
            >
              {submitting ? 'در حال ثبت سفارش...' : 'ثبت سفارش و رفتن به پرداخت'}
            </button>
          </div>
        </div>
      </form>
    </div>
  );
}
