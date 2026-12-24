import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import AdminNav from '../../components/admin/AdminNav.jsx';
import BlogPostFormFields from '../../components/admin/BlogPostFormFields.jsx';
import { createBlogPost } from '../../api/adminBlogApi';

const emptyForm = {
  title: '',
  slug: '',
  excerpt: '',
  coverImageUrl: '',
  content: '',
  published: false,
};

export default function AdminBlogForm() {
  const navigate = useNavigate();
  const [form, setForm] = useState(emptyForm);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setSaving(true);
    try {
      await createBlogPost(form);
      navigate('/admin/blog', { replace: true });
    } catch (err) {
      setError(err.response?.data?.message || 'ذخیره مطلب با خطا مواجه شد.');
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="mx-auto max-w-2xl px-4 py-8">
      <AdminNav />
      <h1 className="mb-4 text-xl font-semibold">مطلب جدید</h1>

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
          {saving ? 'در حال ذخیره...' : 'ذخیره مطلب'}
        </button>
      </form>
    </div>
  );
}
