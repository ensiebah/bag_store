import axiosClient from './axiosClient';

// All of these require an ADMIN JWT (see AdminProductController.java,
// @PreAuthorize("hasRole('ADMIN')")). Product browsing itself
// (GET /api/products, GET /api/products/:id) is already covered by
// productApi.js and works fine for admins too - there's no separate
// "list all products" admin endpoint on the backend.

export function createProduct(payload) {
  return axiosClient.post('/admin/products', payload);
}

export function updateProduct(id, payload) {
  return axiosClient.put(`/admin/products/${id}`, payload);
}

export function deleteProduct(id) {
  return axiosClient.delete(`/admin/products/${id}`);
}

// Images
export function addProductImage(productId, payload) {
  return axiosClient.post(`/admin/products/${productId}/images`, payload);
}

export function deleteProductImage(imageId) {
  return axiosClient.delete(`/admin/products/images/${imageId}`);
}

// Variants (color/size/SKU + stock - a product needs at least one
// active variant with stock > 0 before a customer can add it to cart)
export function addProductVariant(productId, payload) {
  return axiosClient.post(`/admin/products/${productId}/variants`, payload);
}

export function updateProductVariant(variantId, payload) {
  return axiosClient.put(`/admin/products/variants/${variantId}`, payload);
}

export function deleteProductVariant(variantId) {
  return axiosClient.delete(`/admin/products/variants/${variantId}`);
}
