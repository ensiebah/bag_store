import { Helmet } from 'react-helmet-async';

const SITE_NAME = 'کیف مقدم';
const SITE_URL = typeof window !== 'undefined' ? window.location.origin : 'https://moghadam.ir';
const DEFAULT_DESC =
  'کیف مقدم | فروشگاه آنلاین کیف چرم زنانه | کیفیت، استایل مینیمال و ارسال سریع به سراسر کشور';

/**
 * کامپوننت مشترک SEO برای تمام صفحات.
 * title: عنوان صفحه (بدون نام سایت)
 * description: توضیحات متا
 * path: مسیر نسبی برای canonical و og:url (مثلاً /shop)
 * image: تصویر og (اختیاری)
 * type: website | product | article
 * noindex: اگر true باشد robots noindex می‌شود
 * jsonLd: آبجکت یا آرایه اسکیما برای JSON-LD
 */
export default function Seo({
  title,
  description = DEFAULT_DESC,
  path = '/',
  image,
  type = 'website',
  noindex = false,
  jsonLd,
}) {
  const fullTitle = title ? `${title} | ${SITE_NAME}` : `${SITE_NAME} | فروشگاه آنلاین کیف و کفش`;
  const canonical = `${SITE_URL}${path}`;
  const ogImage = image || `${SITE_URL}/og-default.jpg`;

  const scripts = [];
  if (jsonLd) {
    const items = Array.isArray(jsonLd) ? jsonLd : [jsonLd];
    items.forEach((item, i) => {
      scripts.push(
        <script key={i} type="application/ld+json">
          {JSON.stringify(item)}
        </script>
      );
    });
  }

  return (
    <Helmet>
      <html lang="fa" dir="rtl" />
      <title>{fullTitle}</title>
      <meta name="description" content={description} />
      <meta name="robots" content={noindex ? 'noindex, nofollow' : 'index, follow'} />
      <link rel="canonical" href={canonical} />

      {/* Open Graph */}
      <meta property="og:locale" content="fa_IR" />
      <meta property="og:type" content={type} />
      <meta property="og:title" content={fullTitle} />
      <meta property="og:description" content={description} />
      <meta property="og:url" content={canonical} />
      <meta property="og:site_name" content={SITE_NAME} />
      <meta property="og:image" content={ogImage} />

      {/* Twitter */}
      <meta name="twitter:card" content="summary_large_image" />
      <meta name="twitter:title" content={fullTitle} />
      <meta name="twitter:description" content={description} />
      <meta name="twitter:image" content={ogImage} />

      {scripts}
    </Helmet>
  );
}

/** اسکیما سازمان برای صفحه اصلی و صفحات عمومی */
export function organizationJsonLd() {
  return {
    '@context': 'https://schema.org',
    '@type': 'Organization',
    name: 'کیف مقدم',
    url: SITE_URL,
    logo: `${SITE_URL}/logo.png`,
    description: DEFAULT_DESC,
    contactPoint: {
      '@type': 'ContactPoint',
      contactType: 'customer service',
      availableLanguage: 'Persian',
    },
  };
}

/** اسکیما فروشگاه (WebSite + SearchAction) */
export function websiteJsonLd() {
  return {
    '@context': 'https://schema.org',
    '@type': 'WebSite',
    name: 'کیف مقدم',
    url: SITE_URL,
    potentialAction: {
      '@type': 'SearchAction',
      target: {
        '@type': 'EntryPoint',
        urlTemplate: `${SITE_URL}/shop?search={search_term_string}`,
      },
      'query-input': 'required name=search_term_string',
    },
  };
}

/** اسکیما پست وبلاگ (برای rich results و درک بهتر محتوا توسط گوگل) */
export function articleJsonLd(post) {
  if (!post) return null;
  return {
    '@context': 'https://schema.org',
    '@type': 'BlogPosting',
    headline: post.title,
    description: post.excerpt || post.title,
    image: post.coverImageUrl ? [resolveArticleImage(post.coverImageUrl)] : undefined,
    datePublished: post.publishedAt || post.createdAt,
    dateModified: post.publishedAt || post.createdAt,
    author: { '@type': 'Organization', name: 'کیف مقدم' },
    publisher: {
      '@type': 'Organization',
      name: 'کیف مقدم',
      logo: { '@type': 'ImageObject', url: `${SITE_URL}/logo.png` },
    },
    mainEntityOfPage: {
      '@type': 'WebPage',
      '@id': `${SITE_URL}/blog/${post.slug}`,
    },
  };
}

function resolveArticleImage(url) {
  if (!url) return url;
  if (/^https?:\/\//i.test(url)) return url;
  return `${SITE_URL}${url}`;
}

/** اسکیما مسیر صفحه (breadcrumb) برای نمایش بهتر در نتایج گوگل */
export function breadcrumbJsonLd(items) {
  return {
    '@context': 'https://schema.org',
    '@type': 'BreadcrumbList',
    itemListElement: items.map((item, i) => ({
      '@type': 'ListItem',
      position: i + 1,
      name: item.name,
      item: `${SITE_URL}${item.path}`,
    })),
  };
}

/** اسکیما محصول برای صفحه جزئیات */
export function productJsonLd(product, price, imageUrl) {
  if (!product) return null;
  return {
    '@context': 'https://schema.org',
    '@type': 'Product',
    name: product.name,
    description: product.description || product.name,
    image: imageUrl ? [imageUrl] : undefined,
    brand: product.brand
      ? { '@type': 'Brand', name: product.brand }
      : undefined,
    sku: product.id?.toString(),
    offers: {
      '@type': 'Offer',
      url: `${SITE_URL}/products/${product.id}`,
      priceCurrency: 'IRR',
      price: price ?? product.discountedPrice ?? product.price,
      availability: 'https://schema.org/InStock',
      seller: {
        '@type': 'Organization',
        name: 'کیف مقدم',
      },
    },
    aggregateRating:
      product.reviewCount > 0
        ? {
            '@type': 'AggregateRating',
            ratingValue: product.averageRating,
            reviewCount: product.reviewCount,
          }
        : undefined,
  };
}
