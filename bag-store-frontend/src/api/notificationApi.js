import axiosClient from './axiosClient';

export function fetchNotifications(params = {}) {
  return axiosClient.get('/notifications', { params });
}

export function fetchUnreadNotifications(params = {}) {
  return axiosClient.get('/notifications/unread', { params });
}

export function fetchUnreadCount() {
  return axiosClient.get('/notifications/unread/count');
}

export function markNotificationRead(notificationId) {
  return axiosClient.patch(`/notifications/${notificationId}/read`);
}
