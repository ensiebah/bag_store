import axiosClient from './axiosClient';

// All of these require the user to be logged in (JWT attached by
// axiosClient's interceptor). Matches WishlistController.java exactly.
export function fetchWishlist() {
  return axiosClient.get('/wishlist');
}

export function addToWishlist(productId) {
  return axiosClient.post('/wishlist/items', { productId });
}

export function removeFromWishlist(productId) {
  return axiosClient.delete(`/wishlist/items/${productId}`);
}
