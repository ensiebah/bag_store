import { Link } from 'react-router-dom';

export default function Footer() {
  return (
    <footer className="border-t border-stone-200 bg-white">
      <div className="mx-auto max-w-7xl px-4 py-14 md:px-6">
        <div className="grid gap-10 md:grid-cols-4">
          <div className="md:col-span-1">
            <Link to="/" className="text-lg font-semibold text-stone-900">کیف مقدم</Link>
            <p className="mt-1 text-[10px] tracking-wide text-stone-500">کیف و کفش</p>
            <p className="mt-4 text-sm leading-relaxed text-stone-500">
              کیف‌هایی برای لحظه‌های خاص زندگی؛ ترکیبی از کیفیت، استایل و راحتی.
            </p>
          </div>

          <div>
            <h4 className="mb-4 text-sm font-semibold text-stone-900">دسترسی سریع</h4>
            <ul className="space-y-2.5 text-sm text-stone-500">
              <li><Link to="/" className="transition hover:text-stone-900">صفحه اصلی</Link></li>
              <li><Link to="/shop" className="transition hover:text-stone-900">فروشگاه</Link></li>
              <li><Link to="/blog" className="transition hover:text-stone-900">بلاگ</Link></li>
              <li><Link to="/about-us" className="transition hover:text-stone-900">درباره ما</Link></li>
            </ul>
          </div>

          <div>
            <h4 className="mb-4 text-sm font-semibold text-stone-900">خدمات</h4>
            <ul className="space-y-2.5 text-sm text-stone-500">
              <li><Link to="/contact-us" className="transition hover:text-stone-900">تماس با ما</Link></li>
              <li><Link to="/return-policy" className="transition hover:text-stone-900">قوانین بازگشت کالا</Link></li>
              <li>ارسال سریع به سراسر کشور</li>
              <li>پرداخت امن</li>
            </ul>
          </div>

          <div>
            <h4 className="mb-4 text-sm font-semibold text-stone-900">ارتباط</h4>
            <ul className="space-y-2.5 text-sm text-stone-500">
              <li>پشتیبانی ۷ روز هفته</li>
              <li>۹ صبح تا ۱۲ شب</li>
              <li className="pt-2 text-xs text-stone-400">More than just a bag...</li>
            </ul>
          </div>
        </div>

        <div className="mt-12 flex flex-col items-center justify-between gap-4 border-t border-stone-200 pt-6 text-xs text-stone-400 sm:flex-row">
          <p>© {new Date().getFullYear()} کیف مقدم. تمامی حقوق محفوظ است.</p>
          <div className="flex gap-4">
            <span>ضمانت اصالت کالا</span>
            <span>•</span>
            <span>۷ روز ضمانت بازگشت</span>
          </div>
        </div>
      </div>
    </footer>
  );
}
