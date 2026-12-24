import axiosClient from './axiosClient';

export function fetchAdminBlogPosts(params = {}) {
  return axiosClient.get('/admin/blog', { params });
}

export function fetchAdminBlogPost(id) {
  return axiosClient.get(`/admin/blog/${id}`);
}

export function createBlogPost(payload) {
  return axiosClient.post('/admin/blog', payload);
}

export function updateBlogPost(id, payload) {
  return axiosClient.put(`/admin/blog/${id}`, payload);
}

export function deleteBlogPost(id) {
  return axiosClient.delete(`/admin/blog/${id}`);
}
