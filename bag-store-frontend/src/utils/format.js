// Shared formatting helpers so every new page doesn't redefine its own
// copy. (Home.jsx, Cart.jsx, ProductCard.jsx, ProductDetail.jsx already
// have their own local versions of formatPrice from before this phase -
// safe to leave them, or swap them to import from here later.)
// Uploaded images (via the admin file-upload feature) come back from
// the backend as a path relative to the backend itself, e.g.
// "/uploads/3f2a-....jpg" - NOT a full URL. Since the frontend and
// backend run on different origins/ports in dev (3000 vs 8080), that
// relative path needs the backend's origin prefixed before it'll
// actually load in an <img> tag. Pasted external URLs (e.g. from
// imgur, already "https://...") are left untouched.
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';
const BACKEND_ORIGIN = API_BASE_URL.replace(/\/api\/?$/, '');

export function resolveImageUrl(url) {
    if (!url) return url;
    if (/^https?:\/\//i.test(url)) return url;
    return `${BACKEND_ORIGIN}${url}`;
}

export function formatPrice(value) {
    if (value === null || value === undefined) return '';
    return new Intl.NumberFormat('fa-IR').format(value) + ' تومان';
}

export function formatDate(value) {
    if (!value) return '';
    return new Intl.DateTimeFormat('fa-IR', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
    }).format(new Date(value));
}
