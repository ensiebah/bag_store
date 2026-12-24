import axiosClient from './axiosClient';

// Matches PaymentController.java.
// createPayment's response includes "paymentUrl" - for the mock gateway
// this points at our own /payment/mock route (see MockPaymentGateway.java),
// but for a real gateway later it would be an external bank page instead.
export function createPayment({ orderId, gateway = 'mock' }) {
    return axiosClient.post('/payments', { orderId, gateway });
}

export function fetchPaymentByOrder(orderId) {
    return axiosClient.get(`/payments/order/${orderId}`);
}

// This one is intentionally NOT behind auth on the backend (see
// SecurityConfig's permitAll fix) - it's the same endpoint the real
// gateway itself would call, so we call it with no token here too.
export function confirmPaymentCallback({ authority, status }) {
    return axiosClient.get('/payments/callback', { params: { authority, status } });
}