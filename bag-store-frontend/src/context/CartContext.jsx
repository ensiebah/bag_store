import { createContext, useContext, useCallback, useEffect, useState } from 'react';
import { useAuth } from './AuthContext.jsx';
import {
  fetchCart,
  addCartItem,
  addCustomizedCartItem,
  updateCartItem,
  removeCartItem,
  clearCart as clearCartApi,
} from '../api/cartApi';

const CartContext = createContext(null);

export function CartProvider({ children }) {
  const { isAuthenticated } = useAuth();
  const [cart, setCart] = useState(null); // CartResponse: { id, items, total }
  const [loading, setLoading] = useState(false);

  const refresh = useCallback(async () => {
    if (!isAuthenticated) {
      setCart(null);
      return;
    }
    setLoading(true);
    try {
      const res = await fetchCart();
      setCart(res.data);
    } finally {
      setLoading(false);
    }
  }, [isAuthenticated]);

  // Load the cart once we know the user is logged in, and clear it
  // from state (not from the server) on logout.
  useEffect(() => {
    refresh();
  }, [refresh]);

  async function addItem(variantId, quantity = 1) {
    const res = await addCartItem({ variantId, quantity });
    setCart(res.data);
  }

  async function addCustomizedItem(modelId, optionValueIds, quantity = 1) {
    const res = await addCustomizedCartItem({ modelId, optionValueIds, quantity });
    setCart(res.data);
  }

  async function updateItem(itemId, quantity) {
    const res = await updateCartItem(itemId, quantity);
    setCart(res.data);
  }

  async function removeItem(itemId) {
    const res = await removeCartItem(itemId);
    setCart(res.data);
  }

  async function clear() {
    await clearCartApi();
    setCart({ id: cart?.id, items: [], total: 0 });
  }

  const itemCount = cart?.items?.reduce((sum, i) => sum + i.quantity, 0) ?? 0;

  const value = { cart, loading, itemCount, refresh, addItem, addCustomizedItem, updateItem, removeItem, clear };

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

export function useCart() {
  const ctx = useContext(CartContext);
  if (!ctx) throw new Error('useCart must be used inside <CartProvider>');
  return ctx;
}
