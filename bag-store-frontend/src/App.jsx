import { Routes, Route } from 'react-router-dom';
import Navbar from './components/Navbar.jsx';
import Footer from './components/Footer.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import Home from './pages/Home.jsx';
import Shop from './pages/Shop.jsx';
import Login from './pages/Login.jsx';
import Register from './pages/Register.jsx';
import ForgotPassword from './pages/ForgotPassword.jsx';
import ResetPassword from './pages/ResetPassword.jsx';
import VerifyEmail from './pages/VerifyEmail.jsx';
import Profile from './pages/Profile.jsx';
import Notifications from './pages/Notifications.jsx';
import Blog from './pages/Blog.jsx';
import BagCustomizerGallery from './pages/BagCustomizerGallery.jsx';
import BagCustomizer from './pages/BagCustomizer.jsx';
import BlogPost from './pages/BlogPost.jsx';
import AboutUs from './pages/AboutUs.jsx';
import ContactUs from './pages/ContactUs.jsx';
import ReturnPolicy from './pages/ReturnPolicy.jsx';
import ProductDetail from './pages/ProductDetail.jsx';
import Cart from './pages/Cart.jsx';
import Checkout from './pages/Checkout.jsx';
import PaymentMock from './pages/PaymentMock.jsx';
import Orders from './pages/Orders.jsx';
import OrderDetail from './pages/OrderDetail.jsx';
import Wishlist from './pages/Wishlist.jsx';
import AdminDashboard from './pages/admin/AdminDashboard.jsx';
import AdminCategories from './pages/admin/AdminCategories.jsx';
import AdminProducts from './pages/admin/AdminProducts.jsx';
import AdminProductForm from './pages/admin/AdminProductForm.jsx';
import AdminProductEdit from './pages/admin/AdminProductEdit.jsx';
import AdminUsers from './pages/admin/AdminUsers.jsx';
import AdminOrders from './pages/admin/AdminOrders.jsx';
import AdminOrderDetail from './pages/admin/AdminOrderDetail.jsx';
import AdminCoupons from './pages/admin/AdminCoupons.jsx';
import AdminReviews from './pages/admin/AdminReviews.jsx';
import AdminBlog from './pages/admin/AdminBlog.jsx';
import AdminBlogForm from './pages/admin/AdminBlogForm.jsx';
import AdminBlogEdit from './pages/admin/AdminBlogEdit.jsx';
import AdminSiteContent from './pages/admin/AdminSiteContent.jsx';
// Chat import intentionally removed for now (see note by the route
// below) - the underlying files are still at ./pages/Chat.jsx and
// ./api/chatApi.js, untouched, ready to re-enable later.

// Placeholder for pages not built yet. Keeping it here (instead of
// leaving routes commented out) means the nav links in Navbar.jsx
// already work end-to-end and it's obvious what's left.
function NotFound() {
  return (
    <div className="mx-auto max-w-6xl px-4 py-10">
      <h1 className="text-2xl font-semibold text-gray-900">صفحه پیدا نشد</h1>
      <p className="mt-3 text-gray-500">متأسفانه صفحه‌ای که به دنبال آن هستید وجود ندارد.</p>
      <a href="/" className="btn-primary mt-6 inline-block">بازگشت به صفحه اصلی</a>
    </div>
  );
}

export default function App() {
  return (
    <div className="flex min-h-screen flex-col">
      <Navbar />

      <main className="flex-1">
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/shop" element={<Shop />} />
        <Route path="/products/:id" element={<ProductDetail />} />
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/forgot-password" element={<ForgotPassword />} />
        <Route path="/reset-password" element={<ResetPassword />} />
        <Route path="/verify-email" element={<VerifyEmail />} />
        <Route path="/blog" element={<Blog />} />
        <Route path="/customize" element={<BagCustomizerGallery />} />
        <Route path="/customize/:slug" element={<BagCustomizer />} />
        <Route path="/blog/:slug" element={<BlogPost />} />
        <Route path="/about-us" element={<AboutUs />} />
        <Route path="/contact-us" element={<ContactUs />} />
        <Route path="/return-policy" element={<ReturnPolicy />} />

        <Route
          path="/profile"
          element={
            <ProtectedRoute>
              <Profile />
            </ProtectedRoute>
          }
        />

        <Route
          path="/notifications"
          element={
            <ProtectedRoute>
              <Notifications />
            </ProtectedRoute>
          }
        />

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
              <Wishlist />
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
              <AdminDashboard />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/categories"
          element={
            <ProtectedRoute adminOnly>
              <AdminCategories />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/orders"
          element={
            <ProtectedRoute adminOnly>
              <AdminOrders />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/orders/:id"
          element={
            <ProtectedRoute adminOnly>
              <AdminOrderDetail />
            </ProtectedRoute>
          }
        />
        {/*
          AI chat assistant is temporarily disconnected from the site
          (no OpenAI API key configured yet / cost not decided). To
          re-enable: uncomment this route, add back
          `import Chat from './pages/Chat.jsx';` above, and add back
          the "دستیار هوش مصنوعی" Link in Navbar.jsx.

          <Route
            path="/chat"
            element={
              <ProtectedRoute>
                <Chat />
              </ProtectedRoute>
            }
          />
        */}

        <Route
          path="/admin/coupons"
          element={
            <ProtectedRoute adminOnly>
              <AdminCoupons />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/reviews"
          element={
            <ProtectedRoute adminOnly>
              <AdminReviews />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/blog"
          element={
            <ProtectedRoute adminOnly>
              <AdminBlog />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/blog/new"
          element={
            <ProtectedRoute adminOnly>
              <AdminBlogForm />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/blog/:id/edit"
          element={
            <ProtectedRoute adminOnly>
              <AdminBlogEdit />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/content"
          element={
            <ProtectedRoute adminOnly>
              <AdminSiteContent />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/users"
          element={
            <ProtectedRoute adminOnly>
              <AdminUsers />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/products"
          element={
            <ProtectedRoute adminOnly>
              <AdminProducts />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/products/new"
          element={
            <ProtectedRoute adminOnly>
              <AdminProductForm />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/products/:id/edit"
          element={
            <ProtectedRoute adminOnly>
              <AdminProductEdit />
            </ProtectedRoute>
          }
        />

        <Route path="*" element={<NotFound />} />
      </Routes>
      </main>

      <Footer />
    </div>
  );
}
