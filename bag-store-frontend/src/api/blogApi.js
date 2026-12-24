import axiosClient from './axiosClient';

export function fetchBlogPosts(params = {}) {
  return axiosClient.get('/blog', { params });
}

export function fetchBlogPostBySlug(slug) {
  return axiosClient.get(`/blog/slug/${slug}`);
}
