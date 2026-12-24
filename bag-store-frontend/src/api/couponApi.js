import axiosClient from './axiosClient';

// Requires login (used during checkout, which is already a protected
// route). Matches CouponController.java - GET /api/coupons/{code}/discount.
// Returns the discount amount as a plain number/BigDecimal, not an
// object - if the coupon is invalid/expired/not applicable, the
// backend throws and this rejects (handle with try/catch).
export function checkCouponDiscount(code, orderAmount) {
  return axiosClient.get(`/coupons/${encodeURIComponent(code)}/discount`, {
    params: { orderAmount },
  });
}
