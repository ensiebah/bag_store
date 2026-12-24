import { Routes, Route } from 'react-router-dom';
import Navbar from './components/Navbar.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import Home from './pages/Home.jsx';
import Login from './pages/Login.jsx';
import Register from './pages/Register.jsx';
import ProductDetail from './pages/ProductDetail.jsx';
import Cart from './pages/Cart.jsx';
import Checkout from './pages/Checkout.jsx';
import PaymentMock from './pages/PaymentMock.jsx';
import Orders from './pages/Orders.jsx';
import OrderDetail from './pages/OrderDetail.jsx';

// Placeholders for pages built in later phases. Keeping them here
// (instead of leaving routes commented out) means the nav links in
// Navbar.jsx already work end-to-end and it's obvious what's left.
function ComingSoon({ title }) {
  return (
    <div className="mx-auto max-w-6xl px-4 py-10">
      <h1 className="text-xl font-semibold">{title}</h1>
      <p className="mt-2 text-gray-500">در فاز بعدی ساخته می‌شود.</p>
    </div>
  );
}

export default function App() {
  return (
    <div className="min-h-screen">
      <Navbar />

      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/products/:id" element={<ProductDetail />} />
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        <Route
          path="/cart"
          element={
            <ProtectedRoute>
              <Cart />
            </ProtectedRoute>
          }
        />

        <Route
          path="/checkout"
          element={
            <ProtectedRoute>
              <Checkout />
            </ProtectedRoute>
          }
        />

        {/*
          Intentionally NOT wrapped in ProtectedRoute: on a real gateway
          this page doesn't exist at all (the user is on the bank's own
          site), and even here, GET /api/payments/callback is a public
          backend endpoint (see SecurityConfig) - it works the same
          whether or not the browser still has a valid session.
        */}
        <Route path="/payment/mock" element={<PaymentMock />} />

        <Route
          path="/wishlist"
          element={
            <ProtectedRoute>
              <ComingSoon title="علاقه‌مندی‌ها" />
            </ProtectedRoute>
          }
        />
        <Route
          path="/orders"
          element={
            <ProtectedRoute>
              <Orders />
            </ProtectedRoute>
          }
        />
        <Route
          path="/orders/:id"
          element={
            <ProtectedRoute>
              <OrderDetail />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin"
          element={
            <ProtectedRoute adminOnly>
              <ComingSoon title="پنل مدیریت" />
            </ProtectedRoute>
          }
        />

        <Route path="*" element={<ComingSoon title="صفحه پیدا نشد" />} />
      </Routes>
    </div>
  );
}
