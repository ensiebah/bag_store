import { NavLink } from 'react-router-dom';

const linkClass = ({ isActive }) =>
  `shrink-0 rounded px-3 py-1.5 text-sm ${
    isActive ? 'bg-gray-900 text-white' : 'text-gray-700 hover:bg-gray-100'
  }`;

const LINKS = [
  { to: '/admin', end: true, label: 'داشبورد' },
  { to: '/admin/products', label: 'محصولات' },
  { to: '/admin/orders', label: 'سفارش‌ها' },
  { to: '/admin/coupons', label: 'کدهای تخفیف' },
  { to: '/admin/categories', label: 'دسته‌بندی‌ها' },
  { to: '/admin/reviews', label: 'نظرات' },
  { to: '/admin/blog', label: 'وبلاگ' },
  { to: '/admin/content', label: 'صفحات ثابت' },
  { to: '/admin/users', label: 'کاربران' },
];

// روی موبایل ۹ تا تب هم‌زمان جا نمی‌شن؛ به‌جای اینکه فشرده یا خط‌شکسته
// بشن، این نوار به‌صورت افقی اسکرول می‌شه (shrink-0 روی هر لینک یعنی
// عرض طبیعیش رو حفظ می‌کنه، جمع نمی‌شه).
export default function AdminNav() {
  return (
    <nav className="mb-6 flex gap-2 overflow-x-auto border-b pb-4">
      {LINKS.map((link) => (
        <NavLink key={link.to} to={link.to} end={link.end} className={linkClass}>
          {link.label}
        </NavLink>
      ))}
    </nav>
  );
}
