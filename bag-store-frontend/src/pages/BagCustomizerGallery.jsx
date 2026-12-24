import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Seo from '../components/Seo.jsx';
import { fetchCustomizationModels } from '../api/customizationApi';
import { resolveImageUrl, formatPrice } from '../utils/format';

export default function BagCustomizerGallery() {
  const [models, setModels] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchCustomizationModels()
      .then((res) => setModels(res.data))
      .catch(() => setError('دریافت مدل‌های قابل‌سفارشی‌سازی با خطا مواجه شد.'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="mx-auto max-w-6xl px-4 py-10 sm:px-6">
      <Seo
        title="کیف اختصاصی خودت رو بساز"
        description="مدل کیف را انتخاب کن، رنگ و آهنی‌آلات و جزئیاتش را خودت بچین."
        path="/customize"
      />

      <h1 className="text-2xl font-semibold tracking-tight text-stone-900 md:text-3xl">
        کیف اختصاصی خودت رو بساز
      </h1>
      <p className="mt-2 max-w-xl text-sm leading-7 text-stone-600">
        یک مدل را انتخاب کن، بعد رنگ، آهنی‌آلات و بقیه‌ی جزئیات را خودت بچین و
        نتیجه را همان لحظه ببین.
      </p>

      {loading && (
        <div className="mt-8 grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          {Array.from({ length: 3 }).map((_, i) => (
            <div key={i} className="aspect-square animate-pulse rounded-2xl bg-[#ebe3d6]/50" />
          ))}
        </div>
      )}

      {error && (
        <p className="mt-8 rounded-xl border border-red-200 bg-red-50 p-3 text-sm text-red-700">
          {error}
        </p>
      )}

      {!loading && !error && models.length === 0 && (
        <p className="mt-8 text-sm text-stone-500">
          فعلاً هیچ مدلی برای سفارشی‌سازی آماده نیست.
        </p>
      )}

      {!loading && !error && models.length > 0 && (
        <div className="mt-8 grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          {models.map((model) => (
            <Link key={model.id} to={`/customize/${model.slug}`} className="product-card group">
              <div className="aspect-square w-full overflow-hidden bg-[#f5efe6]">
                {model.baseImageUrl ? (
                  <img
                    src={resolveImageUrl(model.baseImageUrl)}
                    alt={model.name}
                    className="h-full w-full object-contain p-6 transition duration-700 ease-out group-hover:scale-[1.03]"
                    loading="lazy"
                  />
                ) : (
                  <div className="flex h-full items-center justify-center text-sm text-stone-400">
                    بدون تصویر
                  </div>
                )}
              </div>
              <div className="flex flex-1 flex-col gap-1 p-4">
                <h2 className="font-medium text-stone-900">{model.name}</h2>
                <p className="text-sm text-stone-500">شروع از {formatPrice(model.basePrice)}</p>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
}
