import axiosClient from './axiosClient';

// Matches OrderController.java. Page<OrderResponse> comes back for the
// list endpoint (content/totalPages/... just like productApi's list call).
export function createOrder({ addressId, couponCode }) {
    return axiosClient.post('/orders', { addressId, couponCode });
}

export function fetchMyOrders(params = {}) {
    return axiosClient.get('/orders', { params });
}

export function fetchOrder(orderId) {
    return axiosClient.get(`/orders/${orderId}`);
}

export function cancelOrder(orderId) {
    return axiosClient.patch(`/orders/${orderId}/cancel`);
}