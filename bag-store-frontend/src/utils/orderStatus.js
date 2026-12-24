// Mirrors OrderStatus.java exactly. Keep this in sync if the backend
// enum ever changes.
export const ORDER_STATUS_LABELS = {
    PENDING_PAYMENT: 'در انتظار پرداخت',
    PAID: 'پرداخت‌شده',
    PROCESSING: 'در حال آماده‌سازی',
    SHIPPED: 'ارسال‌شده',
    DELIVERED: 'تحویل داده‌شده',
    CANCELLED: 'لغو شده',
    REFUNDED: 'بازگشت داده‌شده',
};

export function orderStatusLabel(status) {
    return ORDER_STATUS_LABELS[status] || status;
}

// Small color hint for badges - Tailwind class names, tuned to sit
// inside the site's warm stone/caramel palette instead of clashing
// with generic blue/green/red.
export const ORDER_STATUS_COLORS = {
    PENDING_PAYMENT: 'bg-amber-50 text-amber-700 border-amber-200',
    PAID: 'bg-stone-100 text-stone-700 border-stone-200',
    PROCESSING: 'bg-[#f3e6d2] text-[#8a5a2b] border-[#e3cba3]',
    SHIPPED: 'bg-[#f3e6d2] text-[#8a5a2b] border-[#e3cba3]',
    DELIVERED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
    CANCELLED: 'bg-red-50 text-red-700 border-red-200',
    REFUNDED: 'bg-stone-100 text-stone-500 border-stone-200',
};