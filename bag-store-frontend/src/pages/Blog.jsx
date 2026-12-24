import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Seo from '../components/Seo.jsx';
import { fetchBlogPosts } from '../api/blogApi';
import { resolveImageUrl, formatDate } from '../utils/format';

export default function Blog() {
  const [posts, setPosts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  useEffect(() => {
    setLoading(true);
    fetchBlogPosts({ page, size: 9 })
      .then((res) => {
        setPosts(res.data.content);
        setTotalPages(res.data.totalPages);
      })
      .catch(() => setError('دریافت مطالب وبلاگ با خطا مواجه شد.'))
      .finally(() => setLoading(false));
  }, [page]);

  return (
    <>
      <Seo
        title="وبلاگ"
        description="مطالب و راهنمای خرید کیف از وبلاگ فروشگاه مقدم."
        path="/blog"
      />

      {/* Soft warm hero panel — same sand/camel palette as the rest of
          the site, radial highlight in the corner so it doesn't read
          as a flat gray block. */}
      <section className="relative overflow-hidden">
        <div
          className="relative border-b border-[#e4d8c2]/60"
          style={{
            backgroundImage:
              'radial-gradient(ellipse 90% 100% at 85% -10%, rgba(196,165,116,0.16) 0%, transparent 55%), radial-gradient(ellipse 70% 80% at 5% 110%, rgba(196,165,116,0.10) 0%, transparent 55%), linear-gradient(180deg, #f7f1e6 0%, #f2ebdd 100%)',
          }}
        >
          <div className="mx-auto max-w-5xl px-4 py-12 md:px-6 md:py-16">
            <nav className="mb-5 text-sm text-stone-400" aria-label="مسیر صفحه">
              <Link to="/" className="hover:text-stone-700">صفحه اصلی</Link>
              <span className="mx-2">/</span>
              <span className="text-stone-700">وبلاگ</span>
            </nav>
            <p className="text-xs font-medium tracking-wide text-[#a67c52]">مجله مقدم</p>
            <h1 className="mt-2 text-3xl font-semibold tracking-tight text-stone-900 md:text-4xl">
              وبلاگ مقدم
            </h1>
            <p className="mt-3 max-w-xl text-sm leading-7 text-stone-600">
              راهنمای انتخاب، نگهداری و ست کردن کیف — یادداشت‌هایی از تیم مقدم برای
              کسی که استایل روزمره‌اش برایش مهم است.
            </p>
          </div>
        </div>
      </section>

      <div className="mx-auto max-w-5xl px-4 py-10 md:px-6 md:py-14">
        {loading && (
          <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
            {Array.from({ length: 6 }).map((_, i) => (
              <div key={i} className="overflow-hidden rounded-2xl bg-white/60">
                <div className="aspect-video w-full animate-pulse bg-[#ebe3d6]/60" />
                <div className="space-y-2 p-4">
                  <div className="h-3.5 w-3/4 animate-pulse rounded bg-[#ebe3d6]/60" />
                  <div className="h-3 w-full animate-pulse rounded bg-[#ebe3d6]/40" />
                  <div className="h-3 w-1/2 animate-pulse rounded bg-[#ebe3d6]/40" />
                </div>
              </div>
            ))}
          </div>
        )}

        {error && (
          <p className="rounded-xl border border-red-200 bg-red-50 p-3 text-sm text-red-700">
            {error}
          </p>
        )}

        {!loading && !error && posts.length === 0 && (
          <p className="text-sm text-stone-500">هنوز مطلبی منتشر نشده است.</p>
        )}

        {!loading && !error && posts.length > 0 && (
          <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
            {posts.map((post) => (
              <Link key={post.id} to={`/blog/${post.slug}`} className="product-card group">
                <div className="aspect-video w-full overflow-hidden bg-[#ebe3d6]/50">
                  {post.coverImageUrl ? (
                    <img
                      src={resolveImageUrl(post.coverImageUrl)}
                      alt={post.title}
                      loading="lazy"
                      className="h-full w-full object-cover transition duration-700 ease-out group-hover:scale-[1.03]"
                    />
                  ) : (
                    <div className="flex h-full items-center justify-center text-sm text-stone-400">
                      بدون تصویر
                    </div>
                  )}
                </div>
                <div className="flex flex-1 flex-col gap-1.5 p-4">
                  <h2 className="font-medium leading-6 text-stone-900">{post.title}</h2>
                  {post.excerpt && (
                    <p className="line-clamp-2 text-sm leading-6 text-stone-500">{post.excerpt}</p>
                  )}
                  <p className="mt-auto pt-2 text-xs text-stone-400">
                    {formatDate(post.publishedAt)} · {post.authorName}
                  </p>
                </div>
              </Link>
            ))}
          </div>
        )}

        {totalPages > 1 && (
          <div className="mt-10 flex items-center justify-center gap-3">
            <button
              disabled={page === 0}
              onClick={() => setPage((p) => p - 1)}
              className="btn-secondary !px-5 !py-2 text-xs disabled:cursor-not-allowed disabled:opacity-40"
            >
              قبلی
            </button>
            <span className="text-xs text-stone-500">
              صفحه {page + 1} از {totalPages}
            </span>
            <button
              disabled={page >= totalPages - 1}
              onClick={() => setPage((p) => p + 1)}
              className="btn-secondary !px-5 !py-2 text-xs disabled:cursor-not-allowed disabled:opacity-40"
            >
              بعدی
            </button>
          </div>
        )}
      </div>
    </>
  );
}
