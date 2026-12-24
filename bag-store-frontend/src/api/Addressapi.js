import axiosClient from './axiosClient';

// Matches AddressController.java exactly.
export function fetchAddresses() {
    return axiosClient.get('/addresses');
}

export function fetchAddress(addressId) {
    return axiosClient.get(`/addresses/${addressId}`);
}

export function createAddress(payload) {
    return axiosClient.post('/addresses', payload);
}

export function updateAddress(addressId, payload) {
    return axiosClient.put(`/addresses/${addressId}`, payload);
}

export function deleteAddress(addressId) {
    return axiosClient.delete(`/addresses/${addressId}`);
}