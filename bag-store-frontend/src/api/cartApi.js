import axiosClient from './axiosClient';

// All of these require the user to be logged in (JWT attached by
// axiosClient's interceptor). Matches CartController.java exactly.
export function fetchCart() {
  return axiosClient.get('/cart');
}

export function addCartItem({ variantId, quantity }) {
  return axiosClient.post('/cart/items', { variantId, quantity });
}

// برای افزودن یک کیفِ سفارشی‌سازی‌شده (نه یک واریانت ساده) به سبد
// خرید. optionValueIds باید شامل دقیقاً یک مقدار برای هرکدام از
// گزینه‌های فعالِ آن مدل باشد - اعتبارسنجی نهایی سمت بک‌اند انجام
// می‌شود. هنوز رابط کاربری‌ای این تابع را صدا نمی‌زند؛ برای فاز بعدی
// (رابط کاربری سفارشی‌سازی) آماده شده.
export function addCustomizedCartItem({ modelId, optionValueIds, quantity }) {
  return axiosClient.post('/cart/items/customized', {
    modelId,
    optionValueIds,
    quantity,
  });
}

export function updateCartItem(itemId, quantity) {
  return axiosClient.put(`/cart/items/${itemId}`, null, {
    params: { quantity },
  });
}

export function removeCartItem(itemId) {
  return axiosClient.delete(`/cart/items/${itemId}`);
}

export function clearCart() {
  return axiosClient.delete('/cart');
}
