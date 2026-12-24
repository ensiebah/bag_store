import axiosClient from './axiosClient';

export function fetchAdminSiteContents() {
  return axiosClient.get('/admin/content');
}

export function fetchAdminSiteContent(pageKey) {
  return axiosClient.get(`/admin/content/${pageKey}`);
}

export function updateAdminSiteContent(pageKey, payload) {
  return axiosClient.put(`/admin/content/${pageKey}`, payload);
}
