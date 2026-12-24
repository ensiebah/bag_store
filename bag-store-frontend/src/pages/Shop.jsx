import { useEffect, useState, useCallback } from 'react';
import { useSearchParams, Link } from 'react-router-dom';
import { fetchProducts, fetchProductFilters } from '../api/productApi';
import ProductCard from '../components/ProductCard.jsx';
import Seo, { organizationJsonLd } from '../components/Seo.jsx';
import shopBannerImg from '../assets/home/two-bags-pedestal.jpg';
import { COLOR_SWATCHES, resolveColorHex } from '../utils/colors';



const MATERIAL_OPTIONS = [
  'چرم طبیعی',
  'چرم مصنوعی',
  'جیر',
  'کانواس',
  'کتان',
  'نایلون',
  'بافت',
  'پلی‌استر',
];

const CATEGORY_OPTIONS = [
  { value: 'دوشی', label: 'کیف دوشی' },
  { value: 'دستی', label: 'کیف دستی' },
  { value: 'کوله', label: 'کوله پشتی' },
  { value: 'کراس', label: 'کراس‌بادی' },
];

const SORT_OPTIONS = [
  { value: 'createdAt,desc', label: 'جدیدترین' },
  { value: 'createdAt,asc', label: 'قدیمی‌ترین' },
  { value: 'price,asc', label: 'ارزان‌ترین' },
  { value: 'price,desc', label: 'گران‌ترین' },
  { value: 'averageRating,desc', label: 'بیشترین امتیاز' },
];

const emptyFilters = {
  colors: [],
  materials: [],
  categories: [],
  minPrice: '',
  maxPrice: '',
};

export default function Shop() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [products, setProducts] = useState([]);
  const [search, setSearch] = useState(searchParams.get('search') || '');
  const [filters, setFilters] = useState({
    colors: searchParams.get('color') ? [searchParams.get('color')] : [],
    materials: searchParams.get('material') ? [searchParams.get('material')] : [],
    categories: searchParams.get('cat') ? [searchParams.get('cat')] : [],
    minPrice: searchParams.get('minPrice') || '',
    maxPrice: searchParams.get('maxPrice') || '',
  });
  const [sort, setSort] = useState(searchParams.get('sort') || 'createdAt,desc');
  const [filterOptions, setFilterOptions] = useState({ colors: [], colorOptions: [], materials: [], brands: [] });
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [page, setPage] = useState(Number(searchParams.get('page') || 0));
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  // Draft filters inside drawer (apply on button)
  const [draft, setDraft] = useState(filters);

  useEffect(() => {
    fetchProductFilters()
      .then((res) => setFilterOptions(res.data || { colors: [], materials: [], brands: [] }))
      .catch(() => {});
  }, []);

  useEffect(() => {
    if (drawerOpen) {
      setDraft(filters);
      document.body.style.overflow = 'hidden';
    } else {
      document.body.style.overflow = '';
    }
    return () => {
      document.body.style.overflow = '';
    };
  }, [drawerOpen, filters]);

  const loadProducts = useCallback(
    async (pageValue = page, filtersValue = filters, searchValue = search, sortValue = sort) => {
      setLoading(true);
      setError('');
      try {
        const [sortField, sortDir] = sortValue.split(',');
        const res = await fetchProducts({
          search: searchValue || undefined,
          color: filtersValue.colors?.[0] || undefined,
          material: filtersValue.materials?.[0] || undefined,
          brand: undefined,
          minPrice: filtersValue.minPrice || undefined,
          maxPrice: filtersValue.maxPrice || undefined,
          sort: `${sortField},${sortDir}`,
          page: pageValue,
          size: 12,
        });
        // Client-side category filter if search API doesn't support type
        let list = res.data.content || [];
        if (filtersValue.categories?.length) {
          const q = filtersValue.categories[0];
          list = list.filter(
            (p) =>
              (p.name || '').includes(q) ||
              (p.categoryName || '').includes(q) ||
              (p.description || '').includes(q)
          );
        }
        setProducts(list);
        setTotalPages(res.data.totalPages || 0);
        setTotalElements(res.data.totalElements || list.length);
      } catch (err) {
        setError(
          err.response?.data?.message || 'دریافت محصولات با خطا مواجه شد. لطفاً دوباره تلاش کنید.'
        );
      } finally {
        setLoading(false);
      }
    },
    [page, filters, search, sort]
  );

  useEffect(() => {
    loadProducts();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page, sort]);

  function syncUrl(nextPage, nextFilters, nextSearch, nextSort) {
    const params = new URLSearchParams();
    if (nextSearch) params.set('search', nextSearch);
    if (nextFilters.colors?.[0]) params.set('color', nextFilters.colors[0]);
    if (nextFilters.materials?.[0]) params.set('material', nextFilters.materials[0]);
    if (nextFilters.categories?.[0]) params.set('cat', nextFilters.categories[0]);
    if (nextFilters.minPrice) params.set('minPrice', nextFilters.minPrice);
    if (nextFilters.maxPrice) params.set('maxPrice', nextFilters.maxPrice);
    if (nextSort && nextSort !== 'createdAt,desc') params.set('sort', nextSort);
    if (nextPage > 0) params.set('page', String(nextPage));
    setSearchParams(params, { replace: true });
  }

  function handleSearchSubmit(e) {
    e.preventDefault();
    setPage(0);
    syncUrl(0, filters, search, sort);
    loadProducts(0, filters, search, sort);
  }

  function toggleDraftArray(key, value) {
    setDraft((prev) => {
      const arr = prev[key] || [];
      const exists = arr.includes(value);
      // single-select for color/material/category to match backend
      return { ...prev, [key]: exists ? [] : [value] };
    });
  }

  function applyDraft() {
    setFilters(draft);
    setPage(0);
    setDrawerOpen(false);
    syncUrl(0, draft, search, sort);
    loadProducts(0, draft, search, sort);
  }

  function clearAll() {
    const cleared = emptyFilters;
    setDraft(cleared);
    setFilters(cleared);
    setSearch('');
    setPage(0);
    setSearchParams({}, { replace: true });
    setDrawerOpen(false);
    loadProducts(0, cleared, '', sort);
  }

  function handleSortChange(value) {
    setSort(value);
    setPage(0);
    syncUrl(0, filters, search, value);
  }

  const activeFilterCount =
    (filters.colors?.length || 0) +
    (filters.materials?.length || 0) +
    (filters.categories?.length || 0) +
    (filters.minPrice ? 1 : 0) +
    (filters.maxPrice ? 1 : 0);

  // Prefer API colors if available (mapped through resolveColorHex so
  // e.g. "قرمز" always renders a red circle), else curated swatches.
  const colorList =
    filterOptions.colorOptions?.length > 0
      ? filterOptions.colorOptions.map((c) => ({
          key: c.name,
          label: c.name,
          // رنگی که ادمین موقع ثبت محصول انتخاب کرده اولویت دارد؛
          // حدس زدن از روی نام فقط برای محصولات قدیمی.
          hex: c.hex || resolveColorHex(c.name),
        }))
      : filterOptions.colors?.length > 0
        ? filterOptions.colors.map((c) => ({
            key: c,
            label: c,
            hex: resolveColorHex(c),
          }))
        : COLOR_SWATCHES;

  const materialList =
    filterOptions.materials?.length > 0 ? filterOptions.materials : MATERIAL_OPTIONS;

  return (
    <>
      <Seo
        title="فروشگاه"
        description="خرید آنلاین کیف چرم زنانه از کیف مقدم — دوشی، دستی، کوله و کراس‌بادی با کیفیت عالی و ارسال سریع."
        path="/shop"
        jsonLd={organizationJsonLd()}
      />

      {/* Banner — a compact image band instead of a bare text title,
          so the shop page doesn't open on a flat white header. */}
      <section className="relative flex h-52 items-end overflow-hidden md:h-64">
        <img
          src={shopBannerImg}
          alt=""
          aria-hidden="true"
          className="absolute inset-0 h-full w-full object-cover object-center"
        />
        <div className="absolute inset-0 bg-gradient-to-t from-[#1c1712]/75 via-[#1c1712]/25 to-transparent" />

        <div className="relative mx-auto w-full max-w-7xl px-4 pb-6 md:px-6 md:pb-8">
          <nav className="mb-2 text-xs text-white/70" aria-label="مسیر صفحه">
            <Link to="/" className="transition hover:text-white">
              صفحه اصلی
            </Link>
            <span className="mx-2">/</span>
            <span className="text-white">فروشگاه</span>
          </nav>
          <h1 className="text-2xl font-semibold tracking-tight text-white md:text-3xl">
            فروشگاه
          </h1>
        </div>
      </section>

      <div className="relative mx-auto max-w-7xl px-4 py-10 md:px-6 md:py-14">
        {/* Soft abstract horizon line */}
        <div
          className="pointer-events-none absolute inset-x-0 top-0 h-40 opacity-40"
          aria-hidden="true"
          style={{
            background:
              'radial-gradient(ellipse 80% 100% at 50% -20%, rgba(196,165,116,0.15) 0%, transparent 70%)',
          }}
        />

        {/* Breadcrumb + title now live in the banner above. */}

        {/* Header row */}
        <header className="relative mb-8 flex flex-col gap-6 md:flex-row md:items-end md:justify-between">
          <div>
            <p className="text-sm text-stone-500">
              {totalElements > 0
                ? `${new Intl.NumberFormat('fa-IR').format(totalElements)} محصول`
                : 'مجموعه کیف‌های کیف مقدم'}
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <form onSubmit={handleSearchSubmit} className="relative flex min-w-0 flex-1 sm:flex-initial" role="search">
              <label htmlFor="shop-search" className="sr-only">
                جستجوی محصول
              </label>
              <svg
                className="pointer-events-none absolute right-3 top-1/2 h-[11px] w-[11px] -translate-y-1/2 text-stone-400"
                fill="none"
                viewBox="0 0 24 24"
                stroke="currentColor"
                strokeWidth="1.8"
                aria-hidden="true"
              >
                <path strokeLinecap="round" strokeLinejoin="round" d="M21 21l-4.35-4.35M11 19a8 8 0 100-16 8 8 0 000 16z" />
              </svg>
              <input
                id="shop-search"
                type="search"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="جستجو..."
                className="h-9 w-full min-w-0 rounded-full border border-stone-200/70 bg-white/60 pe-8 ps-3.5 text-xs text-stone-800 outline-none transition placeholder:text-stone-400 focus:border-[#c4a574]/50 focus:bg-white sm:w-40 md:w-48"
              />
            </form>

            <button
              type="button"
              onClick={() => setDrawerOpen(true)}
              className="relative inline-flex h-9 w-9 shrink-0 items-center justify-center rounded-full border border-stone-200/70 bg-white/60 text-stone-500 transition hover:border-[#c4a574]/50 hover:text-stone-800"
              aria-haspopup="dialog"
              aria-expanded={drawerOpen}
              aria-label="فیلتر"
              title="فیلتر"
            >
              {/* Sliders-style filter icon — more minimal than the old three-line + label pill */}
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" aria-hidden="true">
                <path d="M4 6h10M17 6h3M4 12h3M8 12h12M4 18h7M14 18h6" strokeLinecap="round" />
                <circle cx="14" cy="6" r="1.6" fill="currentColor" stroke="none" />
                <circle cx="6" cy="12" r="1.6" fill="currentColor" stroke="none" />
                <circle cx="11" cy="18" r="1.6" fill="currentColor" stroke="none" />
              </svg>
              {activeFilterCount > 0 && (
                <span className="absolute -left-1 -top-1 flex h-3.5 min-w-3.5 items-center justify-center rounded-full bg-[#2a231c] px-0.5 text-[9px] leading-none text-[#faf6f0]">
                  {activeFilterCount}
                </span>
              )}
            </button>

            <div className="relative">
              <label htmlFor="shop-sort" className="sr-only">
                مرتب‌سازی
              </label>
              <select
                id="shop-sort"
                value={sort}
                onChange={(e) => handleSortChange(e.target.value)}
                className="h-9 w-auto cursor-pointer appearance-none rounded-full border border-stone-200/70 bg-white/60 pe-8 ps-3.5 text-xs text-stone-800 outline-none transition focus:border-[#c4a574]/50 focus:bg-white"
              >
                {SORT_OPTIONS.map((opt) => (
                  <option key={opt.value} value={opt.value}>
                    {opt.label}
                  </option>
                ))}
              </select>
              <svg
                className="pointer-events-none absolute left-2.5 top-1/2 h-3 w-3 -translate-y-1/2 text-stone-400"
                fill="none"
                viewBox="0 0 24 24"
                stroke="currentColor"
                aria-hidden="true"
              >
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M19 9l-7 7-7-7" />
              </svg>
            </div>
          </div>
        </header>

        {/* Active filter chips summary */}
        {activeFilterCount > 0 && (
          <div className="relative mb-6 flex flex-wrap items-center gap-2">
            {filters.colors.map((c) => (
              <button
                key={c}
                type="button"
                onClick={() => {
                  const next = { ...filters, colors: [] };
                  setFilters(next);
                  setPage(0);
                  syncUrl(0, next, search, sort);
                  loadProducts(0, next, search, sort);
                }}
                className="filter-chip filter-chip-active inline-flex items-center gap-1.5"
              >
                رنگ: {c}
                <span aria-hidden="true">×</span>
              </button>
            ))}
            {filters.materials.map((m) => (
              <button
                key={m}
                type="button"
                onClick={() => {
                  const next = { ...filters, materials: [] };
                  setFilters(next);
                  setPage(0);
                  syncUrl(0, next, search, sort);
                  loadProducts(0, next, search, sort);
                }}
                className="filter-chip filter-chip-active inline-flex items-center gap-1.5"
              >
                {m}
                <span aria-hidden="true">×</span>
              </button>
            ))}
            {filters.categories.map((c) => (
              <button
                key={c}
                type="button"
                onClick={() => {
                  const next = { ...filters, categories: [] };
                  setFilters(next);
                  setPage(0);
                  syncUrl(0, next, search, sort);
                  loadProducts(0, next, search, sort);
                }}
                className="filter-chip filter-chip-active inline-flex items-center gap-1.5"
              >
                {c}
                <span aria-hidden="true">×</span>
              </button>
            ))}
            {(filters.minPrice || filters.maxPrice) && (
              <button
                type="button"
                onClick={() => {
                  const next = { ...filters, minPrice: '', maxPrice: '' };
                  setFilters(next);
                  setPage(0);
                  syncUrl(0, next, search, sort);
                  loadProducts(0, next, search, sort);
                }}
                className="filter-chip filter-chip-active inline-flex items-center gap-1.5"
              >
                قیمت
                <span aria-hidden="true">×</span>
              </button>
            )}
            <button type="button" onClick={clearAll} className="text-xs text-stone-500 underline hover:text-stone-800">
              پاک کردن همه
            </button>
          </div>
        )}

        {/* Results */}
        {loading && (
          <div className="flex justify-center py-24" role="status" aria-live="polite">
            <div className="flex flex-col items-center gap-3">
              <div className="h-8 w-8 animate-spin rounded-full border-2 border-[#a67c52] border-t-transparent" />
              <p className="text-sm text-stone-500">در حال بارگذاری...</p>
            </div>
          </div>
        )}

        {error && (
          <div className="rounded-2xl bg-red-50/80 p-4 text-center text-sm text-red-800" role="alert">
            {error}
          </div>
        )}

        {!loading && !error && products.length === 0 && (
          <div className="rounded-2xl border border-stone-200/60 bg-white/60 py-20 text-center">
            <p className="text-stone-500">محصولی با این مشخصات پیدا نشد.</p>
            <button type="button" onClick={clearAll} className="mt-4 text-sm text-[#a67c52] hover:underline">
              مشاهده همه محصولات
            </button>
          </div>
        )}

        {!loading && products.length > 0 && (
          <section aria-label="لیست محصولات">
            <div className="grid grid-cols-2 gap-4 sm:gap-5 md:grid-cols-3 lg:grid-cols-4 lg:gap-6">
              {products.map((product) => (
                <ProductCard key={product.id} product={product} />
              ))}
            </div>
          </section>
        )}

        {totalPages > 1 && (
          <nav className="mt-14 flex items-center justify-center gap-4" aria-label="صفحه‌بندی">
            <button
              type="button"
              disabled={page === 0}
              onClick={() => {
                const p = page - 1;
                setPage(p);
                syncUrl(p, filters, search, sort);
              }}
              className="btn-secondary !px-5 !py-2 text-xs disabled:opacity-40"
            >
              قبلی
            </button>
            <span className="text-sm text-stone-500">
              صفحه {new Intl.NumberFormat('fa-IR').format(page + 1)} از{' '}
              {new Intl.NumberFormat('fa-IR').format(totalPages)}
            </span>
            <button
              type="button"
              disabled={page >= totalPages - 1}
              onClick={() => {
                const p = page + 1;
                setPage(p);
                syncUrl(p, filters, search, sort);
              }}
              className="btn-secondary !px-5 !py-2 text-xs disabled:opacity-40"
            >
              بعدی
            </button>
          </nav>
        )}
      </div>

      {/* Filter drawer */}
      {drawerOpen && (
        <>
          <div
            className="filter-overlay"
            onClick={() => setDrawerOpen(false)}
            aria-hidden="true"
          />
          <aside
            className="filter-drawer"
            role="dialog"
            aria-modal="true"
            aria-labelledby="filter-drawer-title"
          >
            <div className="flex items-center justify-between border-b border-stone-200/80 px-5 py-4">
              <h2 id="filter-drawer-title" className="text-base font-semibold text-[#2a231c]">
                فیلترها
              </h2>
              <button
                type="button"
                onClick={() => setDrawerOpen(false)}
                className="flex h-9 w-9 items-center justify-center rounded-full text-stone-500 transition hover:bg-stone-100 hover:text-stone-800"
                aria-label="بستن"
              >
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5">
                  <path d="M6 6l12 12M18 6L6 18" strokeLinecap="round" />
                </svg>
              </button>
            </div>

            <div className="flex-1 overflow-y-auto px-5 py-5">
              {/* Color */}
              <section className="mb-8">
                <h3 className="section-label">رنگ</h3>
                <div className="flex flex-wrap gap-3">
                  {colorList.map((sw) => {
                    const selected = draft.colors.includes(sw.key) || draft.colors.includes(sw.label);
                    return (
                      <button
                        key={sw.key}
                        type="button"
                        title={sw.label}
                        onClick={() => toggleDraftArray('colors', sw.key)}
                        className={`relative h-9 w-9 rounded-full border border-stone-200/80 transition ${
                          selected ? 'swatch-active' : 'hover:scale-105'
                        }`}
                        style={{ backgroundColor: sw.hex }}
                        aria-pressed={selected}
                        aria-label={sw.label}
                      >
                        {selected && (
                          <span
                            className="absolute inset-0 flex items-center justify-center"
                            style={{ color: sw.hex === '#f5f5f5' || sw.hex === '#f5efe6' ? '#2a231c' : '#fff' }}
                          >
                            <svg width="12" height="12" viewBox="0 0 12 12" fill="none">
                              <path d="M2 6l3 3 5-5" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
                            </svg>
                          </span>
                        )}
                      </button>
                    );
                  })}
                </div>
              </section>

              {/* Material */}
              <section className="mb-8">
                <h3 className="section-label">جنس</h3>
                <div className="flex flex-wrap gap-2">
                  {materialList.map((m) => {
                    const selected = draft.materials.includes(m);
                    return (
                      <button
                        key={m}
                        type="button"
                        onClick={() => toggleDraftArray('materials', m)}
                        className={`filter-chip ${selected ? 'filter-chip-active' : ''}`}
                        aria-pressed={selected}
                      >
                        {m}
                      </button>
                    );
                  })}
                </div>
              </section>

              {/* Category */}
              <section className="mb-8">
                <h3 className="section-label">دسته‌بندی</h3>
                <div className="flex flex-wrap gap-2">
                  {CATEGORY_OPTIONS.map((cat) => {
                    const selected = draft.categories.includes(cat.value);
                    return (
                      <button
                        key={cat.value}
                        type="button"
                        onClick={() => toggleDraftArray('categories', cat.value)}
                        className={`filter-chip ${selected ? 'filter-chip-active' : ''}`}
                        aria-pressed={selected}
                      >
                        {cat.label}
                      </button>
                    );
                  })}
                </div>
              </section>

              {/* Price */}
              <section className="mb-8">
                <h3 className="section-label">محدوده قیمت (تومان)</h3>
                <div className="grid grid-cols-2 gap-3">
                  <div>
                    <label htmlFor="min-price" className="mb-1.5 block text-[11px] text-stone-400">
                      از
                    </label>
                    <input
                      id="min-price"
                      type="number"
                      inputMode="numeric"
                      placeholder="۰"
                      value={draft.minPrice}
                      onChange={(e) => setDraft((p) => ({ ...p, minPrice: e.target.value }))}
                      className="input-soft"
                    />
                  </div>
                  <div>
                    <label htmlFor="max-price" className="mb-1.5 block text-[11px] text-stone-400">
                      تا
                    </label>
                    <input
                      id="max-price"
                      type="number"
                      inputMode="numeric"
                      placeholder="—"
                      value={draft.maxPrice}
                      onChange={(e) => setDraft((p) => ({ ...p, maxPrice: e.target.value }))}
                      className="input-soft"
                    />
                  </div>
                </div>
              </section>

              {/* Sort inside drawer */}
              <section className="mb-4 border-t border-stone-200/80 pt-6">
                <h3 className="section-label">مرتب‌سازی</h3>
                <div className="flex flex-col gap-1">
                  {SORT_OPTIONS.map((opt) => (
                    <button
                      key={opt.value}
                      type="button"
                      onClick={() => setSort(opt.value)}
                      className={`rounded-xl px-3 py-2.5 text-right text-sm transition ${
                        sort === opt.value
                          ? 'bg-[#2a231c] font-medium text-[#faf6f0]'
                          : 'text-stone-700 hover:bg-stone-100/80'
                      }`}
                    >
                      {opt.label}
                    </button>
                  ))}
                </div>
              </section>
            </div>

            <div className="flex gap-3 border-t border-stone-200/80 bg-[#faf6f0] px-5 py-4">
              <button type="button" onClick={clearAll} className="btn-secondary flex-1 !py-2.5 text-xs">
                پاک کردن
              </button>
              <button type="button" onClick={applyDraft} className="btn-primary flex-1 !py-2.5 text-xs">
                اعمال فیلتر
              </button>
            </div>
          </aside>
        </>
      )}
    </>
  );
}
