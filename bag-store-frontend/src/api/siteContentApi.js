import axiosClient from './axiosClient';

// Public read for the three admin-editable static pages: about-us,
// contact-us, return-policy. Always resolves - the backend falls
// back to sensible defaults if an admin hasn't saved anything yet.
export function fetchSiteContent(pageKey) {
  return axiosClient.get(`/content/${pageKey}`);
}
