import axiosClient from './axiosClient';

export function fetchPendingReviews(params = {}) {
  return axiosClient.get('/admin/reviews/pending', { params });
}

export function approveReview(reviewId) {
  return axiosClient.patch(`/admin/reviews/${reviewId}/approve`);
}

export function rejectReview(reviewId) {
  return axiosClient.patch(`/admin/reviews/${reviewId}/reject`);
}
