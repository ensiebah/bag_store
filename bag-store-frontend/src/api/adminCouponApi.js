import axiosClient from './axiosClient';

// All admin-only, matches AdminCouponController.java
// (@RequestMapping("/api/admin/coupons")).
export function fetchCoupons(params = {}) {
  return axiosClient.get('/admin/coupons', { params });
}

export function createCoupon(payload) {
  return axiosClient.post('/admin/coupons', payload);
}

export function updateCoupon(id, payload) {
  return axiosClient.put(`/admin/coupons/${id}`, payload);
}

export function deactivateCoupon(id) {
  return axiosClient.patch(`/admin/coupons/${id}/deactivate`);
}

export function deleteCoupon(id) {
  return axiosClient.delete(`/admin/coupons/${id}`);
}
