import axiosClient from './axiosClient';

// Public: only ever returns approved reviews (see ReviewController /
// ReviewService on the backend - pending reviews are never exposed
// on this endpoint).
export function fetchProductReviews(productId, params = {}) {
  return axiosClient.get(`/reviews/product/${productId}`, { params });
}

// Requires login. The backend also requires the user to have
// actually purchased (and received) this product, and rejects a
// second review for the same product - both come back as a normal
// error response with a "message" field, which the UI shows as-is.
export function createReview({ productId, rating, title, comment }) {
  return axiosClient.post('/reviews', { productId, rating, title, comment });
}
