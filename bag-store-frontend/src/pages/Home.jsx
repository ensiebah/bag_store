import { useEffect, useState, useRef, useCallback } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import Reveal from '../components/Reveal.jsx';
import { fetchProducts } from '../api/productApi';
import ProductCard from '../components/ProductCard.jsx';
import Seo, { organizationJsonLd, websiteJsonLd } from '../components/Seo.jsx';
import brandStoryImg from '../assets/home/brand-story.jpg';

// Hero background rotates through these, in order, starting with the
// original image. All images are preloaded (they're just <img> tags
// stacked and cross-faded via opacity) so switching is seamless.
const HERO_IMAGES = [
  {
    src: '/hero-bags.png',
    alt: 'کیف و کفش لوکس مقدم در فضای معماری مینیمال',
    objectPosition: 'center center',
  },
  {
    src: '/hero-2.jpg',
    alt: 'کیف دوشی خاکستری مقدم در حال استفاده روزمره',
    objectPosition: 'center center',
  },
  {
    src: '/hero-4.jpg',
    alt: 'کیف دستی کوچک مشکی و قهوه‌ای مقدم',
    objectPosition: 'center center',
  },
  {
    src: '/hero-5.jpg',
    alt: 'کیف دوشی قهوه‌ای بزرگ مقدم روی میز چوبی',
    objectPosition: 'center center',
  },
  {
    // این عکس کلوزآپ است؛ object-cover آن را بیش از حد زوم می‌کند.
    // با contain کل سوژه دیده می‌شود و پس‌زمینه تیره خالی‌ها را پر می‌کند.
    src: '/hero-6.png',
    alt: 'کیف دستی مشکی مقدم در دست',
    objectPosition: 'center center',
  },
];

const HERO_INTERVAL_MS = 5000;

const BAG_CATEGORIES = [
  {
    title: 'کیف دوشی',
    desc: 'روزمره و شیک',
    to: '/shop?search=دوشی',
    icon: (
      <svg className="h-[18px] w-[18px]" fill="none" viewBox="0 0 24 24" stroke="currentColor">
        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M4 10.5c0-1.1.9-2 2-2h12a2 2 0 012 2v8a2 2 0 01-2 2H6a2 2 0 01-2-2v-8z" />
        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M8 8.5V7a4 4 0 118 0v1.5" />
      </svg>
    ),
  },
  {
    title: 'کیف دستی',
    desc: 'مجلسی و رسمی',
    to: '/shop?search=دستی',
    icon: (
      <svg className="h-[18px] w-[18px]" fill="none" viewBox="0 0 24 24" stroke="currentColor">
        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M5 11a1 1 0 011-1h12a1 1 0 011 1l-1 9a1 1 0 01-1 1H7a1 1 0 01-1-1l-1-9z" />
        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M9 10V8a3 3 0 116 0v2" />
        <circle cx="12" cy="14.5" r="0.9" fill="currentColor" stroke="none" />
      </svg>
    ),
  },
  {
    title: 'کوله پشتی',
    desc: 'راحت و کاربردی',
    to: '/shop?search=کوله',
    icon: (
      <svg className="h-[18px] w-[18px]" fill="none" viewBox="0 0 24 24" stroke="currentColor">
        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M6 9a2 2 0 012-2h8a2 2 0 012 2v10a2 2 0 01-2 2H8a2 2 0 01-2-2V9z" />
        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M9 7V6a3 3 0 116 0v1M9 13h6" />
      </svg>
    ),
  },
  {
    title: 'کیف کراس‌بادی',
    desc: 'سبک و جمع‌وجور',
    to: '/shop?search=کراس',
    icon: (
      <svg className="h-[18px] w-[18px]" fill="none" viewBox="0 0 24 24" stroke="currentColor">
        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M7 13a1.5 1.5 0 011.5-1.5h7A1.5 1.5 0 0117 13v5a1.5 1.5 0 01-1.5 1.5h-7A1.5 1.5 0 017 18v-5z" />
        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M18 4L8.5 11.5" />
      </svg>
    ),
  },
];

const BENEFITS = [
  { title: 'ارسال سریع', desc: 'به سراسر کشور', icon: (
    <svg className="h-[18px] w-[18px]" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M13 16V6a1 1 0 00-1-1H4a1 1 0 00-1 1v10a1 1 0 001 1h1m8-1a1 1 0 01-1 1H9m4-1V8a1 1 0 011-1h2.586a1 1 0 01.707.293l3.414 3.414a1 1 0 01.293.707V16a1 1 0 01-1 1h-1m-6-1a1 1 0 001 1h1M5 17a2 2 0 104 0m-4 0a2 2 0 114 0m6 0a2 2 0 104 0m-4 0a2 2 0 114 0" /></svg>
  )},
  { title: 'ضمانت اصالت', desc: 'و بازگشت کالا', icon: (
    <svg className="h-[18px] w-[18px]" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" /></svg>
  )},
  { title: 'پرداخت امن', desc: 'با درگاه‌های معتبر', icon: (
    <svg className="h-[18px] w-[18px]" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M3 10h18M7 15h1m4 0h1m-7 4h12a3 3 0 003-3V8a3 3 0 00-3-3H6a3 3 0 00-3 3v8a3 3 0 003 3z" /></svg>
  )},
  { title: 'پشتیبانی ۷ روزه', desc: '۹ صبح تا ۱۲ شب', icon: (
    <svg className="h-[18px] w-[18px]" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M18.364 5.636l-3.536 3.536m0 5.656l3.536 3.536M9.172 9.172L5.636 5.636m3.536 9.192l-3.536 3.536M21 12a9 9 0 11-18 0 9 9 0 0118 0zm-5 0a4 4 0 11-8 0 4 4 0 018 0z" /></svg>
  )},
];

export default function Home() {
  const { isAuthenticated, user } = useAuth();
  const [featured, setFeatured] = useState([]);
  const [featuredLoading, setFeaturedLoading] = useState(true);
  const [heroIndex, setHeroIndex] = useState(0);
  const [heroPaused, setHeroPaused] = useState(false);
  // با هر تعامل کاربر (کلیک/سوایپ/فلش) این عدد عوض می‌شود و باعث
  // ری‌استارت شدن تایمر می‌شود؛ وگرنه ممکن بود کاربر عکس را رد کند و
  // نیم‌ثانیه بعد تایمر قبلی دوباره عکس را عوض کند.
  const [heroTick, setHeroTick] = useState(0);
  const touchStartX = useRef(null);

  const goToHero = useCallback((index) => {
    setHeroIndex(((index % HERO_IMAGES.length) + HERO_IMAGES.length) % HERO_IMAGES.length);
    setHeroTick((t) => t + 1);
  }, []);

  const nextHero = useCallback(() => goToHero(heroIndex + 1), [goToHero, heroIndex]);
  const prevHero = useCallback(() => goToHero(heroIndex - 1), [goToHero, heroIndex]);

  useEffect(() => {
    if (heroPaused) return undefined;
    const timer = setInterval(() => {
      setHeroIndex((i) => (i + 1) % HERO_IMAGES.length);
    }, HERO_INTERVAL_MS);
    return () => clearInterval(timer);
  }, [heroPaused, heroTick]);

  // رد کردن اسلاید با کلیدهای جهت‌دار (در حالت RTL جهت‌ها برعکس‌اند)
  useEffect(() => {
    function onKeyDown(e) {
      if (e.key === 'ArrowLeft') nextHero();
      else if (e.key === 'ArrowRight') prevHero();
    }
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [nextHero, prevHero]);

  function handleTouchStart(e) {
    touchStartX.current = e.changedTouches[0].clientX;
  }

  function handleTouchEnd(e) {
    if (touchStartX.current === null) return;
    const delta = e.changedTouches[0].clientX - touchStartX.current;
    touchStartX.current = null;
    if (Math.abs(delta) < 45) return; // حرکت خیلی کوتاه = کلیک، نه سوایپ
    if (delta < 0) nextHero();
    else prevHero();
  }

  useEffect(() => {
    // Real, crawlable product content on the homepage — both for
    // visitors landing here first, and for search engines (an
    // e-commerce home page with zero products linked from it is a
    // missed opportunity for internal linking and indexing).
    fetchProducts({ featured: true, size: 8, sort: 'createdAt,desc' })
      .then((res) => setFeatured(res.data.content || []))
      .catch(() => setFeatured([]))
      .finally(() => setFeaturedLoading(false));
  }, []);

  return (
    <>
      <Seo
        title={null}
        description="کیف مقدم | فروشگاه آنلاین کیف زنانه با طراحی لوکس و مینیمال. کیفیت، استایل و راحتی با ارسال سریع به سراسر کشور."
        path="/"
        jsonLd={[organizationJsonLd(), websiteJsonLd()]}
      />

      {/* Hero — same for every visitor (this is what search engines see too) */}
      <section
        className="group/hero relative min-h-[88vh] overflow-hidden"
        aria-labelledby="hero-heading"
        aria-roledescription="carousel"
        onMouseEnter={() => setHeroPaused(true)}
        onMouseLeave={() => setHeroPaused(false)}
        onTouchStart={handleTouchStart}
        onTouchEnd={handleTouchEnd}
      >
        <div className="absolute inset-0">
          {HERO_IMAGES.map((img, i) => (
            <div
              key={img.src}
              className="absolute inset-0 transition-opacity duration-1000 ease-in-out"
              style={{
                opacity: i === heroIndex ? 1 : 0,
                backgroundColor: img.bg || 'transparent',
              }}
              aria-hidden={i === heroIndex ? undefined : true}
            >
              <img
                src={img.src}
                alt={i === heroIndex ? img.alt : ''}
                className="absolute inset-0 h-full w-full transition-opacity duration-1000 ease-in-out"
                style={{
                  objectFit: img.objectFit || 'cover',
                  objectPosition: img.objectPosition || 'center center',
                }}
              />
            </div>
          ))}
          <div className="absolute inset-0 bg-gradient-to-l from-black/55 via-black/35 to-black/20" />
        </div>

        {/* دکمه‌های رد کردن اسلاید */}
        <button
          type="button"
          onClick={prevHero}
          aria-label="تصویر قبلی"
          className="absolute start-3 top-1/2 z-10 flex h-10 w-10 -translate-y-1/2 items-center justify-center rounded-full border border-white/30 bg-black/20 text-white backdrop-blur-sm transition hover:bg-black/40 focus:opacity-100 focus:outline-none focus:ring-2 focus:ring-white/60 md:opacity-0 md:group-hover/hero:opacity-100 md:start-6 md:h-11 md:w-11"
        >
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" aria-hidden="true">
            <path d="M9 6l6 6-6 6" strokeLinecap="round" strokeLinejoin="round" />
          </svg>
        </button>
        <button
          type="button"
          onClick={nextHero}
          aria-label="تصویر بعدی"
          className="absolute end-3 top-1/2 z-10 flex h-10 w-10 -translate-y-1/2 items-center justify-center rounded-full border border-white/30 bg-black/20 text-white backdrop-blur-sm transition hover:bg-black/40 focus:opacity-100 focus:outline-none focus:ring-2 focus:ring-white/60 md:opacity-0 md:group-hover/hero:opacity-100 md:end-6 md:h-11 md:w-11"
        >
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" aria-hidden="true">
            <path d="M15 6l-6 6 6 6" strokeLinecap="round" strokeLinejoin="round" />
          </svg>
        </button>

        {/* نشانگرهای اسلایدشو */}
        <div className="absolute bottom-6 start-1/2 z-10 flex -translate-x-1/2 gap-2 md:bottom-8">
          {HERO_IMAGES.map((img, i) => (
            <button
              key={img.src}
              type="button"
              onClick={() => goToHero(i)}
              aria-label={`نمایش تصویر ${i + 1}`}
              aria-current={i === heroIndex}
              className="h-1.5 rounded-full transition-all duration-300"
              style={{
                width: i === heroIndex ? '22px' : '8px',
                backgroundColor: i === heroIndex ? '#fff' : 'rgba(255,255,255,0.45)',
              }}
            />
          ))}
        </div>

        <div className="relative mx-auto flex min-h-[88vh] max-w-7xl flex-col justify-end px-4 pb-16 pt-28 md:justify-center md:px-6 md:pb-24 md:pt-20">
          <div className="max-w-xl text-white">
            <p className="mb-3 text-xs font-medium tracking-wide text-white/80 md:text-sm">
              مقدم
            </p>
            <h1
              id="hero-heading"
              className="text-3xl font-bold leading-[1.25] md:text-5xl lg:text-[3.25rem]"
            >
              هر قدم،
              <br />
              یک داستان جدید
            </h1>
            <p className="mt-5 max-w-md text-sm leading-relaxed text-white/85 md:text-base">
              کیف‌هایی برای لحظه‌های خاص زندگی؛
              <br />
              ترکیبی از کیفیت، استایل و راحتی.
            </p>
            <div className="mt-8 flex flex-wrap items-center gap-3">
              <Link
                to="/shop"
                className="inline-flex items-center justify-center rounded-full bg-white px-8 py-3 text-sm font-medium text-stone-900 transition hover:bg-stone-100"
              >
                مشاهده محصولات
              </Link>
              <Link
                to="/about-us"
                className="inline-flex items-center justify-center rounded-full border border-white/40 bg-white/10 px-8 py-3 text-sm font-medium text-white backdrop-blur transition hover:bg-white/20"
              >
                داستان ما
              </Link>
            </div>
          </div>
        </div>
      </section>

      {/* نوار خوش‌آمدگویی — فقط برای کاربر لاگین‌کرده، خیلی سبک و بدون سروصدا */}
      {isAuthenticated && (
        <section className="border-b border-stone-200/80 bg-[#2a231c]" aria-label="خوش‌آمدگویی">
          <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-3 px-4 py-3 text-sm text-[#f0e9de] md:px-6">
            <p>
              سلام{user?.firstName ? ` ${user.firstName}` : ''}، خوش برگشتی 👋
            </p>
            <div className="flex items-center gap-4 text-xs">
              <Link to="/orders" className="underline-offset-2 transition hover:underline">
                سفارش‌های من
              </Link>
              <Link to="/wishlist" className="underline-offset-2 transition hover:underline">
                علاقه‌مندی‌ها
              </Link>
            </div>
          </div>
        </section>
      )}

      {/* Category shortcuts — bags only. Minimal treatment on purpose:
          no card boxes/shadows (four identical white cards in a row
          read as generic SaaS chrome) — just an outlined icon mark
          and a label, with a quiet underline on hover. */}
      <section className="bg-[#faf7f2]" aria-labelledby="cat-heading">
        <div className="mx-auto max-w-7xl px-4 py-12 md:px-6 md:py-16">
          <div className="mb-10 text-center">
            <h2 id="cat-heading" className="section-title">دسته‌بندی کیف‌ها</h2>
            <p className="section-sub">انتخاب بر اساس سبک و کاربرد</p>
          </div>
          <div className="grid grid-cols-2 gap-y-8 md:grid-cols-4 md:gap-x-4">
            {BAG_CATEGORIES.map((cat, i) => (
              <Reveal key={cat.title} delay={i * 80}>
              <Link
                to={cat.to}
                className="group flex flex-col items-center gap-3 text-center"
              >
                <span
                  className="flex h-12 w-12 items-center justify-center rounded-full border border-[#c4a574]/40 text-[#a67c52] transition-all duration-300 ease-out group-hover:-translate-y-1 group-hover:scale-110 group-hover:border-[#2a231c] group-hover:bg-[#2a231c] group-hover:text-[#faf6f0] group-hover:shadow-lg group-hover:shadow-[#2a231c]/20 group-active:scale-95"
                  aria-hidden="true"
                >
                  {cat.icon}
                </span>
                <span>
                  <h3 className="text-sm font-semibold text-stone-900 transition group-hover:text-[#2a231c]">
                    {cat.title}
                  </h3>
                  <p className="mt-0.5 text-xs text-stone-400">{cat.desc}</p>
                </span>
              </Link>
              </Reveal>
            ))}
          </div>
        </div>
      </section>

      {/* Featured products — real, crawlable, links to actual product pages */}
      {(featuredLoading || featured.length > 0) && (
        <section className="bg-white" aria-labelledby="featured-heading">
          <div className="mx-auto max-w-7xl px-4 py-12 md:px-6 md:py-16">
            <div className="mb-8 flex items-end justify-between">
              <div>
                <h2 id="featured-heading" className="section-title !text-right">
                  پیشنهاد ویژه
                </h2>
                <p className="section-sub !text-right">چند مدل که این هفته بیشتر دیده شدن</p>
              </div>
              <Link to="/shop" className="hidden text-sm text-stone-500 hover:text-stone-900 sm:inline">
                مشاهده همه ←
              </Link>
            </div>

            {featuredLoading ? (
              <div className="flex justify-center py-10">
                <div className="h-7 w-7 animate-spin rounded-full border-2 border-[#a67c52] border-t-transparent" />
              </div>
            ) : (
              <div className="grid grid-cols-2 gap-4 sm:gap-5 md:grid-cols-4 lg:gap-6">
                {featured.slice(0, 4).map((product) => (
                  <ProductCard key={product.id} product={product} />
                ))}
              </div>
            )}

            <div className="mt-8 text-center sm:hidden">
              <Link to="/shop" className="btn-secondary">
                مشاهده همه محصولات
              </Link>
            </div>
          </div>
        </section>
      )}

      {/* Benefits — a slim trust strip. Kept visually distinct from the
          category cards above (no boxes/borders), but this time with a
          soft, barely-there gradient instead of a bold solid color. */}
      <section
        aria-labelledby="benefits-heading"
        style={{
          background:
            'linear-gradient(180deg, rgba(217,205,184,0.5) 0%, rgba(235,227,214,0.6) 100%)',
        }}
      >
        <div className="mx-auto max-w-7xl px-4 py-6 md:px-6 md:py-7">
          <h2 id="benefits-heading" className="sr-only">مزایای خرید از کیف مقدم</h2>
          <div className="grid grid-cols-2 divide-y divide-stone-400/15 md:grid-cols-4 md:divide-y-0 md:divide-x md:divide-x-reverse">
            {BENEFITS.map((b) => (
              <div
                key={b.title}
                className="group/benefit flex cursor-default items-center gap-3 px-4 py-4 first:pt-0 md:justify-center md:py-2"
              >
                <span
                  className="flex h-8 w-8 shrink-0 items-center justify-center text-[#a67c52]/80 transition-transform duration-300 ease-out group-hover/benefit:scale-125 group-hover/benefit:text-[#a67c52] group-active/benefit:scale-95"
                  aria-hidden="true"
                >
                  {b.icon}
                </span>
                <div>
                  <h3 className="text-sm font-medium text-stone-800">{b.title}</h3>
                  <p className="text-xs text-stone-500">{b.desc}</p>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Brand / editorial CTA */}
      <section className="bg-white" aria-labelledby="brand-cta-heading">
        <div className="mx-auto grid max-w-7xl items-center gap-10 px-4 py-16 md:grid-cols-2 md:px-6 md:py-24">
          <div className="order-2 md:order-1">
            <p className="text-xs font-medium tracking-wide text-stone-500">درباره کیف مقدم</p>
            <h2 id="brand-cta-heading" className="mt-3 text-2xl font-semibold text-stone-900 md:text-3xl">
              بیش از یک کیف
            </h2>
            <p className="mt-4 max-w-md text-sm leading-relaxed text-stone-600">
              در کیف مقدم هر کیف با دقت در متریال، دوخت و فرم طراحی می‌شود تا هم روزمره باشد و هم ماندگار.
              ما به استایل مینیمال، کیفیت واقعی و تجربه‌ی خرید مطمئن اعتقاد داریم.
            </p>
            <Link to="/about-us" className="btn-secondary mt-8 inline-flex">
              بیشتر بدانید
            </Link>
          </div>
          <div className="order-1 overflow-hidden rounded-3xl md:order-2">
            <img
              src={brandStoryImg}
              alt="کیف چرم دست‌دوز کیف مقدم در کنار گل‌های خشک"
              className="aspect-[4/3] w-full object-cover"
            />
          </div>
        </div>
      </section>

      {/* Final CTA strip — different for logged-in vs logged-out */}
      <section className="border-t border-stone-200 bg-[#faf7f2]" aria-labelledby="final-cta">
        <div className="mx-auto max-w-3xl px-4 py-16 text-center md:px-6">
          {isAuthenticated ? (
            <>
              <h2 id="final-cta" className="text-xl font-semibold text-stone-900 md:text-2xl">
                کیف بعدیت رو پیدا کردی؟
              </h2>
              <p className="mx-auto mt-3 max-w-md text-sm text-stone-500">
                سبد خریدت همیشه همینجا منتظرته.
              </p>
              <Link to="/cart" className="btn-primary mt-8 inline-flex">
                رفتن به سبد خرید
              </Link>
            </>
          ) : (
            <>
              <h2 id="final-cta" className="text-xl font-semibold text-stone-900 md:text-2xl">
                آماده کشف مجموعه جدید هستید؟
              </h2>
              <p className="mx-auto mt-3 max-w-md text-sm text-stone-500">
                همه مدل‌های دوشی، دستی، کوله و کراس‌بادی در فروشگاه منتظر شماست.
              </p>
              <Link to="/shop" className="btn-primary mt-8 inline-flex">
                رفتن به فروشگاه
              </Link>
            </>
          )}
        </div>
      </section>
    </>
  );
}
