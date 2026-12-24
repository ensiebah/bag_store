import axiosClient from './axiosClient';

// All admin-only, matches AdminOrderController.java
// (@RequestMapping("/api/admin/orders")).
export function fetchAllOrders(params = {}) {
  return axiosClient.get('/admin/orders', { params });
}

export function fetchOrderForAdmin(orderId) {
  return axiosClient.get(`/admin/orders/${orderId}`);
}

// status is a query param on the backend (@RequestParam OrderStatus
// status), not a request body.
export function updateOrderStatus(orderId, status) {
  return axiosClient.patch(`/admin/orders/${orderId}/status`, null, {
    params: { status },
  });
}
