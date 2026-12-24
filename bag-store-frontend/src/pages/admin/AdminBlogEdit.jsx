import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import AdminNav from '../../components/admin/AdminNav.jsx';
import BlogPostFormFields from '../../components/admin/BlogPostFormFields.jsx';
import { fetchAdminBlogPost, updateBlogPost } from '../../api/adminBlogApi';

export default function AdminBlogEdit() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [form, setForm] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchAdminBlogPost(id)
      .then((res) => {
        const { title, slug, excerpt, coverImageUrl, content, published } = res.data;
        setForm({ title, slug, excerpt: excerpt ?? '', coverImageUrl: coverImageUrl ?? '', content, published });
      })
      .catch(() => setError('دریافت مطلب با خطا مواجه شد.'))
      .finally(() => setLoading(false));
  }, [id]);

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setSaving(true);
    try {
      await updateBlogPost(id, form);
      navigate('/admin/blog', { replace: true });
    } catch (err) {
      setError(err.response?.data?.message || 'ذخیره تغییرات با خطا مواجه شد.');
    } finally {
      setSaving(false);
    }
  }

  if (loading) {
    return <p className="mx-auto max-w-2xl px-4 py-8 text-gray-500">در حال بارگذاری...</p>;
  }

  if (!form) {
    return <p className="mx-auto max-w-2xl px-4 py-8 text-red-700">{error}</p>;
  }

  return (
    <div className="mx-auto max-w-2xl px-4 py-8">
      <AdminNav />
      <h1 className="mb-4 text-xl font-semibold">ویرایش مطلب</h1>

      {error && (
        <p className="mb-3 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
      )}

      <form onSubmit={handleSubmit} className="rounded border bg-white p-4">
        <BlogPostFormFields form={form} onChange={setForm} />
        <button
          type="submit"
          disabled={saving}
          className="mt-4 w-full rounded bg-gray-900 py-2 text-white disabled:opacity-50"
        >
          {saving ? 'در حال ذخیره...' : 'ذخیره تغییرات'}
        </button>
      </form>
    </div>
  );
}
