import axiosClient from './axiosClient';

// Matches AdminDashboardController.java - GET /api/admin/dashboard.
export function fetchDashboardStats() {
  return axiosClient.get('/admin/dashboard');
}
