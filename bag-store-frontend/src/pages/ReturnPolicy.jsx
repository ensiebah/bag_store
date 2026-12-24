import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Seo from '../components/Seo.jsx';
import SiteContentBody from '../components/SiteContentBody.jsx';
import { fetchSiteContent } from '../api/siteContentApi';

export default function ReturnPolicy() {
  const [content, setContent] = useState(null);

  useEffect(() => {
    fetchSiteContent('return-policy')
      .then((res) => setContent(res.data))
      .catch(() => setContent(null));
  }, []);

  return (
    <>
      <Seo
        title="قوانین بازگشت کالا"
        description="مهلت، شرایط و نحوه‌ی بازگشت کالا و عودت وجه در فروشگاه کیف مقدم."
        path="/return-policy"
      />

      <div className="mx-auto max-w-2xl px-4 py-12 md:px-6 md:py-20">
        <nav className="mb-8 text-sm text-stone-400" aria-label="مسیر صفحه">
          <Link to="/" className="hover:text-stone-700">صفحه اصلی</Link>
          <span className="mx-2">/</span>
          <span className="text-stone-700">قوانین بازگشت کالا</span>
        </nav>

        <h1 className="text-3xl font-semibold tracking-tight text-stone-900 md:text-4xl">
          {content?.title || 'قوانین بازگشت کالا'}
        </h1>

        <div className="mt-6 rounded-2xl border border-[#c4a574]/25 bg-white/70 p-5 md:p-6">
          <SiteContentBody
            text={content?.body}
            className="text-sm leading-7 text-stone-600 [&_h2]:text-stone-900"
          />
        </div>

        <p className="mt-6 text-sm text-stone-500">
          برای ثبت درخواست بازگشت کالا، از طریق صفحه{' '}
          <Link to="/contact-us" className="text-[#a67c52] hover:underline">ارتباط با ما</Link>{' '}
          با ما در تماس باشید.
        </p>
      </div>
    </>
  );
}
