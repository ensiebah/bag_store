import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { fetchBlogPostBySlug } from '../api/blogApi';
import { resolveImageUrl, formatDate } from '../utils/format';
import Seo, { articleJsonLd, breadcrumbJsonLd } from '../components/Seo.jsx';

export default function BlogPost() {
  const { slug } = useParams();
  const [post, setPost] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    setLoading(true);
    setError('');
    fetchBlogPostBySlug(slug)
      .then((res) => setPost(res.data))
      .catch(() => setError('این مطلب پیدا نشد.'))
      .finally(() => setLoading(false));
  }, [slug]);

  if (loading) {
    return <p className="mx-auto max-w-2xl px-4 py-12 text-sm text-stone-500">در حال بارگذاری...</p>;
  }

  if (error || !post) {
    return (
      <div className="mx-auto max-w-2xl px-4 py-12">
        <p className="rounded-xl border border-red-200 bg-red-50 p-3 text-sm text-red-700">{error}</p>
        <Link to="/blog" className="mt-4 inline-block text-sm text-[#a67c52] hover:underline">
          ← بازگشت به وبلاگ
        </Link>
      </div>
    );
  }

  return (
    <article className="mx-auto max-w-2xl px-4 py-10 md:py-14">
      <Seo
        title={post.title}
        description={(post.excerpt || post.title).slice(0, 155)}
        path={`/blog/${post.slug}`}
        image={post.coverImageUrl ? resolveImageUrl(post.coverImageUrl) : undefined}
        type="article"
        jsonLd={[
          articleJsonLd(post),
          breadcrumbJsonLd([
            { name: 'صفحه اصلی', path: '/' },
            { name: 'وبلاگ', path: '/blog' },
            { name: post.title, path: `/blog/${post.slug}` },
          ]),
        ]}
      />

      <nav className="mb-6 text-sm text-stone-400" aria-label="مسیر صفحه">
        <Link to="/" className="hover:text-stone-700">صفحه اصلی</Link>
        <span className="mx-2">/</span>
        <Link to="/blog" className="hover:text-stone-700">وبلاگ</Link>
        <span className="mx-2">/</span>
        <span className="text-stone-700">{post.title}</span>
      </nav>

      <h1 className="text-2xl font-semibold tracking-tight text-stone-900 md:text-3xl">
        {post.title}
      </h1>
      <p className="mt-2 text-xs text-stone-400">
        {formatDate(post.publishedAt)} · نویسنده: {post.authorName}
      </p>

      {post.coverImageUrl && (
        <div className="mt-6 overflow-hidden rounded-2xl shadow-[0_8px_40px_rgba(28,25,23,0.08)]">
          <img
            src={resolveImageUrl(post.coverImageUrl)}
            alt={post.title}
            className="aspect-video w-full object-cover"
          />
        </div>
      )}

      <div className="mt-8 max-w-none whitespace-pre-line text-sm leading-7 text-stone-700">
        {post.content}
      </div>

      <Link
        to="/blog"
        className="mt-10 inline-flex text-sm text-[#a67c52] hover:underline"
      >
        ← بازگشت به وبلاگ
      </Link>
    </article>
  );
}
