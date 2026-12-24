import axios from 'axios';

// Central Axios instance. Every API call in the app should go
// through this file instead of creating new axios() calls, so the
// base URL and auth header logic stay in one place.
const axiosClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Attach the JWT (if we have one) to every outgoing request.
// The token is written to localStorage by AuthContext after login.
axiosClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('bagstore_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// If the backend ever answers 401 (token missing/expired/invalid),
// clear the stored session so the UI doesn't stay in a "logged in"
// state that no longer works, and send the user back to login.
axiosClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('bagstore_token');
      localStorage.removeItem('bagstore_user');
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default axiosClient;
