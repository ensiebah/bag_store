import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import AdminNav from '../../components/admin/AdminNav.jsx';
import { fetchAdminBlogPosts, deleteBlogPost } from '../../api/adminBlogApi';
import { formatDate } from '../../utils/format';

export default function AdminBlog() {
  const [posts, setPosts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState(null);

  useEffect(() => {
    load();
  }, []);

  function load() {
    setLoading(true);
    fetchAdminBlogPosts({ size: 50 })
      .then((res) => setPosts(res.data.content))
      .catch(() => setError('دریافت مطالب با خطا مواجه شد.'))
      .finally(() => setLoading(false));
  }

  async function handleDelete(id) {
    if (!window.confirm('این مطلب حذف شود؟')) return;
    setBusyId(id);
    try {
      await deleteBlogPost(id);
      setPosts((prev) => prev.filter((p) => p.id !== id));
    } catch {
      setError('حذف مطلب با خطا مواجه شد.');
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="mx-auto max-w-4xl px-4 py-8">
      <AdminNav />

      <div className="mb-4 flex items-center justify-between">
        <h1 className="text-xl font-semibold">مدیریت وبلاگ</h1>
        <Link
          to="/admin/blog/new"
          className="rounded bg-gray-900 px-4 py-2 text-sm text-white"
        >
          + مطلب جدید
        </Link>
      </div>

      {error && (
        <p className="mb-3 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
      )}

      {loading ? (
        <p className="text-gray-500">در حال بارگذاری...</p>
      ) : posts.length === 0 ? (
        <p className="rounded border bg-white p-6 text-center text-gray-500">
          هنوز مطلبی ثبت نشده.
        </p>
      ) : (
        <div className="divide-y rounded border bg-white">
          {posts.map((post) => (
            <div key={post.id} className="flex items-center justify-between p-4">
              <div>
                <p className="font-medium">{post.title}</p>
                <p className="text-xs text-gray-400">
                  {post.published ? 'منتشرشده' : 'پیش‌نویس'} · {formatDate(post.createdAt)}
                </p>
              </div>
              <div className="flex gap-3 text-sm">
                <Link to={`/admin/blog/${post.id}/edit`} className="underline">
                  ویرایش
                </Link>
                <button
                  onClick={() => handleDelete(post.id)}
                  disabled={busyId === post.id}
                  className="text-red-700 underline disabled:opacity-50"
                >
                  حذف
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
