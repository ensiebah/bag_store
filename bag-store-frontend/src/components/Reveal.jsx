import { useEffect, useRef, useState } from 'react';

/**
 * محتوا را هنگام وارد شدن به کادر دید، با یک محو‌شدن و حرکت ملایم به
 * بالا نمایش می‌دهد. فقط یک بار اجرا می‌شود (بعد از دیده شدن، observer
 * قطع می‌شود) تا اسکرول بالا/پایین باعث پرش مکرر نشود.
 *
 * اگر کاربر در تنظیمات سیستمش «کاهش حرکت» را فعال کرده باشد، هیچ
 * انیمیشنی اجرا نمی‌شود و محتوا مستقیماً نمایش داده می‌شود.
 */
export default function Reveal({ children, delay = 0, className = '' }) {
  const ref = useRef(null);
  const [visible, setVisible] = useState(false);

  useEffect(() => {
    const prefersReducedMotion = window.matchMedia(
      '(prefers-reduced-motion: reduce)'
    ).matches;

    // اگر IntersectionObserver در دسترس نبود، محتوا باید به‌هرحال
    // دیده شود — نه اینکه برای همیشه نامرئی بماند.
    if (prefersReducedMotion || typeof IntersectionObserver === 'undefined') {
      setVisible(true);
      return undefined;
    }

    const node = ref.current;
    if (!node) return undefined;

    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            setVisible(true);
            observer.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.12, rootMargin: '0px 0px -40px 0px' }
    );

    observer.observe(node);
    return () => observer.disconnect();
  }, []);

  return (
    <div
      ref={ref}
      className={`transition-all duration-700 ease-out ${
        visible ? 'translate-y-0 opacity-100' : 'translate-y-6 opacity-0'
      } ${className}`}
      style={{ transitionDelay: visible ? `${delay}ms` : '0ms' }}
    >
      {children}
    </div>
  );
}
