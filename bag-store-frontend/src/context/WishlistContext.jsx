import { createContext, useContext, useCallback, useEffect, useState } from 'react';
import { useAuth } from './AuthContext.jsx';
import {
  fetchWishlist,
  addToWishlist,
  removeFromWishlist,
} from '../api/wishlistApi';

const WishlistContext = createContext(null);

export function WishlistProvider({ children }) {
  const { isAuthenticated } = useAuth();
  const [wishlist, setWishlist] = useState(null); // WishlistResponse: { id, items }
  const [loading, setLoading] = useState(false);

  const refresh = useCallback(async () => {
    if (!isAuthenticated) {
      setWishlist(null);
      return;
    }
    setLoading(true);
    try {
      const res = await fetchWishlist();
      setWishlist(res.data);
    } finally {
      setLoading(false);
    }
  }, [isAuthenticated]);

  // Load the wishlist once we know the user is logged in, and clear
  // it from state (not from the server) on logout.
  useEffect(() => {
    refresh();
  }, [refresh]);

  async function addProduct(productId) {
    const res = await addToWishlist(productId);
    setWishlist(res.data);
  }

  async function removeProduct(productId) {
    const res = await removeFromWishlist(productId);
    setWishlist(res.data);
  }

  // Lets ProductCard/ProductDetail toggle the heart icon without each
  // one re-deriving this from wishlist.items itself.
  function isWishlisted(productId) {
    return wishlist?.items?.some((item) => item.productId === productId) ?? false;
  }

  async function toggle(productId) {
    if (isWishlisted(productId)) {
      await removeProduct(productId);
    } else {
      await addProduct(productId);
    }
  }

  const itemCount = wishlist?.items?.length ?? 0;

  const value = {
    wishlist,
    loading,
    itemCount,
    refresh,
    addProduct,
    removeProduct,
    isWishlisted,
    toggle,
  };

  return <WishlistContext.Provider value={value}>{children}</WishlistContext.Provider>;
}

export function useWishlist() {
  const ctx = useContext(WishlistContext);
  if (!ctx) throw new Error('useWishlist must be used inside <WishlistProvider>');
  return ctx;
}
