import axiosClient from './axiosClient';

// GET /api/products?search=&categoryId=&minPrice=&maxPrice=&brand=&color=&featured=&page=&size=
// Spring returns a Page<ProductResponse>: { content: [...], totalPages, totalElements, number, ... }
export function fetchProducts(params = {}) {
  return axiosClient.get('/products', { params });
}

export function fetchProductBySlug(slug) {
  return axiosClient.get(`/products/slug/${slug}`);
}

export function fetchProductById(id) {
  return axiosClient.get(`/products/${id}`);
}

// Distinct colors/materials/brands across active products, for
// populating filter dropdowns.
export function fetchProductFilters() {
  return axiosClient.get('/products/filters');
}
