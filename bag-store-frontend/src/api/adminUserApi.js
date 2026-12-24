import axiosClient from './axiosClient';

// All of these require an ADMIN JWT - matches AdminController.java
// (@RequestMapping("/api/admin/users")).
export function fetchUsers(params = {}) {
  return axiosClient.get('/admin/users', { params });
}

export function enableUser(id) {
  return axiosClient.patch(`/admin/users/${id}/enable`);
}

export function disableUser(id) {
  return axiosClient.patch(`/admin/users/${id}/disable`);
}

// role is a query param on the backend (@RequestParam Role role),
// not a request body - must be "USER" or "ADMIN".
export function changeUserRole(id, role) {
  return axiosClient.patch(`/admin/users/${id}/role`, null, { params: { role } });
}
