import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { useWishlist } from '../context/WishlistContext.jsx';
import { resolveImageUrl, formatPrice } from '../utils/format';

export default function ProductCard({ product }) {
  const { isAuthenticated } = useAuth();
  const { isWishlisted, toggle } = useWishlist();
  const [busy, setBusy] = useState(false);

  const mainImage =
    product.images?.find((img) => img.mainImage)?.imageUrl ??
    product.images?.[0]?.imageUrl;

  const hasDiscount =
    product.discountedPrice != null && product.discountedPrice < product.price;

  // Sold out: no active variant left with any stock at all. Shown
  // right in the listing card - no click needed - so shoppers don't
  // waste a tap opening a product they can't buy.
  const activeVariants = product.variants?.filter((v) => v.active) ?? [];
  const isSoldOut =
    activeVariants.length > 0 && activeVariants.every((v) => (v.stock ?? 0) <= 0);

  const wishlisted = isWishlisted(product.id);

  async function handleWishlistClick(e) {
    e.preventDefault();
    e.stopPropagation();
    if (!isAuthenticated) {
      window.location.href = '/login';
      return;
    }
    setBusy(true);
    try {
      await toggle(product.id);
    } finally {
      setBusy(false);
    }
  }

  return (
    <Link
      to={`/products/${product.id}`}
      className={`product-card group ${
        isSoldOut ? 'border border-[#2a231c]/15' : ''
      }`}
      aria-label={isSoldOut ? `${product.name} - ناموجود` : undefined}
    >
      <button
        type="button"
        onClick={handleWishlistClick}
        disabled={busy}
        aria-label={wishlisted ? 'حذف از علاقه‌مندی‌ها' : 'افزودن به علاقه‌مندی‌ها'}
        className="absolute left-3 top-3 z-10 flex h-9 w-9 items-center justify-center rounded-full bg-white/95 text-stone-500 shadow-sm backdrop-blur-sm transition hover:scale-105 disabled:opacity-50"
      >
        {wishlisted ? (
          <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5 text-[#6e3f42]" viewBox="0 0 20 20" fill="currentColor">
            <path fillRule="evenodd" d="M3.172 5.172a4 4 0 015.656 0L10 6.343l1.172-1.171a4 4 0 115.656 5.656L10 17.657l-6.828-6.829a4 4 0 010-5.656z" clipRule="evenodd" />
          </svg>
        ) : (
          <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
          </svg>
        )}
      </button>

      <div className="relative aspect-[4/5] w-full overflow-hidden bg-[#ebe3d6]/50">
        {mainImage ? (
          <img
            src={resolveImageUrl(mainImage)}
            alt={product.name}
            className={`h-full w-full object-cover transition duration-700 ease-out ${
              isSoldOut
                ? 'grayscale-[60%] brightness-[0.8] sepia-[0.15]'
                : 'group-hover:scale-[1.03]'
            }`}
            loading="lazy"
          />
        ) : (
          <div className="flex h-full items-center justify-center text-sm text-stone-400">بدون تصویر</div>
        )}
        {isSoldOut && (
          <div
            className="pointer-events-none absolute inset-0 bg-[#2a231c]/15"
            aria-hidden="true"
          />
        )}
      </div>

      <div className="flex flex-1 flex-col gap-1 px-4 pb-4 pt-3.5">
        <h3 className="text-sm font-medium leading-snug text-[#2a231c] line-clamp-2">{product.name}</h3>
        {product.brand && <span className="text-xs text-stone-400">{product.brand}</span>}
        <div className="mt-auto flex items-baseline gap-2 pt-2">
          {hasDiscount ? (
            <>
              <span className="text-sm font-semibold text-[#2a231c]">{formatPrice(product.discountedPrice)}</span>
              <span className="text-xs text-stone-400 line-through">{formatPrice(product.price)}</span>
            </>
          ) : (
            <span className="text-sm font-semibold text-[#2a231c]">{formatPrice(product.price)}</span>
          )}
        </div>
        {product.reviewCount > 0 && (
          <div className="flex items-center gap-1 text-xs text-stone-400">
            <span className="text-amber-600/80">★</span>
            <span>{product.averageRating?.toFixed(1)}</span>
            <span>({product.reviewCount} نظر)</span>
          </div>
        )}
      </div>
    </Link>
  );
}
