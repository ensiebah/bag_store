import axiosClient from './axiosClient';

// Public reads (GET /api/categories/**) - matches CategoryController.java
export function fetchCategories() {
  return axiosClient.get('/categories');
}

// Admin writes (POST/PUT/DELETE /api/admin/categories/**) - matches
// AdminCategoryController.java. Requires an ADMIN JWT.
export function createCategory(payload) {
  return axiosClient.post('/admin/categories', payload);
}

export function updateCategory(id, payload) {
  return axiosClient.put(`/admin/categories/${id}`, payload);
}

export function deleteCategory(id) {
  return axiosClient.delete(`/admin/categories/${id}`);
}
