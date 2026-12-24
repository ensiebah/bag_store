import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Seo from '../components/Seo.jsx';
import SiteContentBody from '../components/SiteContentBody.jsx';
import { fetchSiteContent } from '../api/siteContentApi';

export default function AboutUs() {
  const [content, setContent] = useState(null);

  useEffect(() => {
    fetchSiteContent('about-us')
      .then((res) => setContent(res.data))
      .catch(() => setContent(null));
  }, []);

  return (
    <>
      <Seo
        title="درباره ما"
        description="داستان برند مقدم — کیف‌های زنانه با طراحی مینیمال، متریال باکیفیت و نگاه لوکس به جزئیات."
        path="/about-us"
      />

      <article className="mx-auto max-w-7xl px-4 py-12 md:px-6 md:py-20">
        <nav className="mb-8 text-sm text-stone-400" aria-label="مسیر صفحه">
          <Link to="/" className="hover:text-stone-700">صفحه اصلی</Link>
          <span className="mx-2">/</span>
          <span className="text-stone-700">درباره ما</span>
        </nav>

        <div className="grid items-center gap-12 md:grid-cols-2">
          <div>
            <p className="text-xs font-medium tracking-wide text-stone-500">کیف مقدم</p>
            <h1 className="mt-3 text-3xl font-semibold tracking-tight text-stone-900 md:text-4xl">
              {content?.title || 'بیش از یک کیف'}
            </h1>
            <SiteContentBody
              text={content?.body}
              className="mt-6 text-sm leading-7 text-stone-600"
            />
            <Link to="/shop" className="btn-primary mt-8 inline-flex">
              مشاهده محصولات
            </Link>
          </div>
          <div className="overflow-hidden rounded-3xl shadow-[0_8px_40px_rgba(28,25,23,0.08)]">
            <img
              src="/about-us-story.jpg"
              alt="دو مدل با کت‌وشلوار و روسری، همراه با کیف‌های چرم مقدم"
              className="aspect-[4/5] w-full object-cover md:aspect-[3/4]"
            />
          </div>
        </div>
      </article>
    </>
  );
}
