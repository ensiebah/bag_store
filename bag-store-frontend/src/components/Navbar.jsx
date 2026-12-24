import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { useCart } from '../context/CartContext.jsx';
import { useWishlist } from '../context/WishlistContext.jsx';
import { useNotifications } from '../context/NotificationContext.jsx';
import { useState } from 'react';

const NAV = [
  { to: '/', label: 'صفحه اصلی' },
  { to: '/shop', label: 'فروشگاه' },
  { to: '/customize', label: 'کیف اختصاصی' },
  { to: '/about-us', label: 'درباره ما' },
  { to: '/blog', label: 'بلاگ' },
  { to: '/contact-us', label: 'تماس با ما' },
];

export default function Navbar() {
  const { isAuthenticated, isAdmin, logout } = useAuth();
  const { itemCount } = useCart();
  const { itemCount: wishlistCount } = useWishlist();
  const { unreadCount } = useNotifications();
  const navigate = useNavigate();
  const location = useLocation();
  const [mobileOpen, setMobileOpen] = useState(false);
  const [accountOpen, setAccountOpen] = useState(false);

  function handleLogout() {
    logout();
    navigate('/login');
  }

  return (
    <header className="sticky top-0 z-50 border-b border-stone-200/80 bg-[#faf7f2]/90 backdrop-blur-md">
      <nav className="mx-auto flex max-w-7xl items-center justify-between gap-4 px-4 py-3.5 md:px-6">
        {/* Logo */}
        <Link to="/" className="flex shrink-0 flex-col leading-none">
          <span className="text-xl font-semibold text-stone-900">کیف مقدم</span>
          <span className="mt-0.5 text-[10px] tracking-wide text-stone-500">کیف و کفش</span>
        </Link>

        {/* Desktop nav */}
        <ul className="hidden items-center gap-7 text-sm font-medium text-stone-600 md:flex">
          {NAV.map((item) => (
            <li key={item.to}>
              <Link
                to={item.to}
                className={`transition hover:text-stone-900 ${
                  location.pathname === item.to ? 'text-stone-900' : ''
                }`}
              >
                {item.label}
              </Link>
            </li>
          ))}
          {isAdmin && (
            <li>
              <Link to="/admin" className="text-[#7a3e3e] transition hover:opacity-80">
                مدیریت
              </Link>
            </li>
          )}
        </ul>

        {/* Icons */}
        <div className="flex items-center gap-1.5 text-stone-700">
          {isAuthenticated ? (
            <>
              <div className="relative">
                <button
                  type="button"
                  onClick={() => setAccountOpen((v) => !v)}
                  className="flex h-10 w-10 items-center justify-center rounded-full transition hover:bg-stone-100"
                  title="حساب کاربری"
                  aria-label="حساب کاربری"
                  aria-haspopup="menu"
                  aria-expanded={accountOpen}
                >
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                  </svg>
                </button>

                {accountOpen && (
                  <>
                    {/* کلیک روی هر جای صفحه منو رو می‌بنده */}
                    <div
                      className="fixed inset-0 z-40"
                      onClick={() => setAccountOpen(false)}
                      aria-hidden="true"
                    />
                    <div
                      role="menu"
                      className="absolute left-0 top-full z-50 mt-2 w-48 overflow-hidden rounded-2xl border border-stone-200/80 bg-white shadow-[0_12px_40px_rgba(42,35,28,0.12)]"
                    >
                      <Link
                        to="/profile"
                        onClick={() => setAccountOpen(false)}
                        className="block px-4 py-2.5 text-sm text-stone-700 transition hover:bg-stone-50"
                        role="menuitem"
                      >
                        پروفایل
                      </Link>
                      <Link
                        to="/orders"
                        onClick={() => setAccountOpen(false)}
                        className="block px-4 py-2.5 text-sm text-stone-700 transition hover:bg-stone-50"
                        role="menuitem"
                      >
                        سفارش‌ها
                      </Link>
                      <Link
                        to="/notifications"
                        onClick={() => setAccountOpen(false)}
                        className="block px-4 py-2.5 text-sm text-stone-700 transition hover:bg-stone-50"
                        role="menuitem"
                      >
                        اعلان‌ها{unreadCount > 0 ? ` (${unreadCount})` : ''}
                      </Link>
                      <button
                        type="button"
                        onClick={() => {
                          setAccountOpen(false);
                          handleLogout();
                        }}
                        className="block w-full border-t border-stone-100 px-4 py-2.5 text-right text-sm text-red-700 transition hover:bg-red-50"
                        role="menuitem"
                      >
                        خروج از حساب
                      </button>
                    </div>
                  </>
                )}
              </div>
              <Link
                to="/wishlist"
                className="relative flex h-10 w-10 items-center justify-center rounded-full transition hover:bg-stone-100"
                title="علاقه‌مندی‌ها"
                aria-label="علاقه‌مندی‌ها"
              >
                <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
                </svg>
                {wishlistCount > 0 && (
                  <span className="absolute top-1 left-1 flex h-4 min-w-4 items-center justify-center rounded-full bg-stone-900 px-1 text-[10px] text-white">
                    {wishlistCount}
                  </span>
                )}
              </Link>
              <Link
                to="/cart"
                className="relative flex h-10 w-10 items-center justify-center rounded-full transition hover:bg-stone-100"
                title="سبد خرید"
                aria-label="سبد خرید"
              >
                <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z" />
                </svg>
                {itemCount > 0 && (
                  <span className="absolute top-1 left-1 flex h-4 min-w-4 items-center justify-center rounded-full bg-stone-900 px-1 text-[10px] text-white">
                    {itemCount}
                  </span>
                )}
              </Link>
            </>
          ) : (
            <>
              <Link to="/login" className="btn-ghost hidden sm:inline-flex">
                ورود
              </Link>
              <Link to="/register" className="btn-primary !px-4 !py-2 text-xs">
                ثبت‌نام
              </Link>
            </>
          )}

          <button
            type="button"
            onClick={() => setMobileOpen(!mobileOpen)}
            className="flex h-10 w-10 items-center justify-center rounded-full transition hover:bg-stone-100 md:hidden"
            aria-label="منو"
            aria-expanded={mobileOpen}
          >
            <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              {mobileOpen ? (
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M6 18L18 6M6 6l12 12" />
              ) : (
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M4 6h16M4 12h16M4 18h16" />
              )}
            </svg>
          </button>
        </div>
      </nav>

      {mobileOpen && (
        <div className="border-t border-stone-200 bg-[#faf7f2] px-4 py-4 md:hidden">
          <ul className="flex flex-col gap-3 text-sm font-medium text-stone-700">
            {NAV.map((item) => (
              <li key={item.to}>
                <Link to={item.to} onClick={() => setMobileOpen(false)} className="block py-1">
                  {item.label}
                </Link>
              </li>
            ))}
            {isAuthenticated && (
              <>
                <li>
                  <Link to="/orders" onClick={() => setMobileOpen(false)} className="block py-1">
                    سفارش‌ها
                  </Link>
                </li>
                <li>
                  <Link to="/notifications" onClick={() => setMobileOpen(false)} className="block py-1">
                    اعلان‌ها{unreadCount > 0 ? ` (${unreadCount})` : ''}
                  </Link>
                </li>
              </>
            )}
            {isAdmin && (
              <li>
                <Link to="/admin" onClick={() => setMobileOpen(false)} className="block py-1 text-[#7a3e3e]">
                  مدیریت
                </Link>
              </li>
            )}
            {isAuthenticated ? (
              <li>
                <button type="button" onClick={() => { handleLogout(); setMobileOpen(false); }} className="py-1 text-red-700">
                  خروج
                </button>
              </li>
            ) : (
              <li>
                <Link to="/login" onClick={() => setMobileOpen(false)} className="block py-1">
                  ورود / ثبت‌نام
                </Link>
              </li>
            )}
          </ul>
        </div>
      )}
    </header>
  );
}
