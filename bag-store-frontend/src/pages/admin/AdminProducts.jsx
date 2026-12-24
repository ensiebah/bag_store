import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import AdminNav from '../../components/admin/AdminNav.jsx';
import { fetchProducts } from '../../api/productApi';
import { deleteProduct } from '../../api/adminProductApi';
import { formatPrice, resolveImageUrl } from '../../utils/format';

export default function AdminProducts() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page]);

  async function load() {
    setLoading(true);
    setError('');
    try {
      // GET /api/products isn't filtered by "active", so admins see
      // everything here, including products they've turned off.
      const res = await fetchProducts({ page, size: 20, sort: 'createdAt,desc' });
      setProducts(res.data.content);
      setTotalPages(res.data.totalPages);
    } catch (err) {
      setError('دریافت محصولات با خطا مواجه شد.');
    } finally {
      setLoading(false);
    }
  }

  async function handleDelete(id) {
    if (!window.confirm('این محصول حذف شود؟ این کار قابل بازگشت نیست.')) return;
    setError('');
    try {
      await deleteProduct(id);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'حذف محصول با خطا مواجه شد.');
    }
  }

  return (
    <div className="mx-auto max-w-6xl px-4 py-8">
      <h1 className="mb-1 text-xl font-semibold">پنل مدیریت</h1>
      <AdminNav />

      <div className="mb-4 flex items-center justify-between">
        <h2 className="text-lg font-medium">محصولات</h2>
        <Link
          to="/admin/products/new"
          className="rounded bg-gray-900 px-4 py-2 text-sm text-white"
        >
          + ثبت آگهی جدید
        </Link>
      </div>

      {error && (
        <p className="mb-4 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
      )}

      {loading ? (
        <p className="text-gray-500">در حال بارگذاری...</p>
      ) : products.length === 0 ? (
        <div className="rounded border bg-white p-8 text-center text-gray-500">
          هنوز محصولی ثبت نشده.
          <div className="mt-3">
            <Link to="/admin/products/new" className="underline">
              اولین آگهی رو بساز
            </Link>
          </div>
        </div>
      ) : (
        <div className="divide-y rounded border bg-white">
          {products.map((p) => {
            const totalStock = p.variants?.reduce((sum, v) => sum + (v.stock ?? 0), 0) ?? 0;
            return (
              <div key={p.id} className="flex flex-wrap items-center gap-4 p-3">
                <div className="h-12 w-12 shrink-0 overflow-hidden rounded bg-gray-100">
                  {p.images?.[0]?.imageUrl && (
                    <img
                      src={resolveImageUrl(p.images[0].imageUrl)}
                      alt={p.name}
                      className="h-full w-full object-cover"
                    />
                  )}
                </div>

                <div className="min-w-[140px] flex-1">
                  <p className="font-medium">{p.name}</p>
                  <p className="text-xs text-gray-500">
                    {formatPrice(p.price)}
                    {' · '}
                    موجودی کل: {totalStock}
                    {!p.active && (
                      <span className="mr-2 rounded bg-yellow-100 px-1.5 py-0.5 text-yellow-800">
                        غیرفعال
                      </span>
                    )}
                  </p>
                </div>

                <Link
                  to={`/admin/products/${p.id}/edit`}
                  className="text-sm text-gray-700 underline"
                >
                  ویرایش
                </Link>
                <button
                  onClick={() => handleDelete(p.id)}
                  className="text-sm text-red-600 underline"
                >
                  حذف
                </button>
              </div>
            );
          })}
        </div>
      )}

      {totalPages > 1 && (
        <div className="mt-6 flex items-center justify-center gap-3">
          <button
            disabled={page === 0}
            onClick={() => setPage((p) => p - 1)}
            className="rounded border px-3 py-1 disabled:opacity-40"
          >
            قبلی
          </button>
          <span className="text-sm text-gray-600">
            صفحه {page + 1} از {totalPages}
          </span>
          <button
            disabled={page >= totalPages - 1}
            onClick={() => setPage((p) => p + 1)}
            className="rounded border px-3 py-1 disabled:opacity-40"
          >
            بعدی
          </button>
        </div>
      )}
    </div>
  );
}
