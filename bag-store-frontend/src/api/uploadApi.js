import axiosClient from './axiosClient';

// Admin-only, matches UploadController.java (POST /api/admin/uploads/image).
// Returns { url: "/uploads/<uuid>.jpg" } - a path relative to the
// backend, not a full URL. Combine it with the backend's origin
// wherever you render it (see resolveImageUrl in utils/format.js).
export function uploadImage(file) {
  const formData = new FormData();
  formData.append('file', file);

  // IMPORTANT: axiosClient's default header is 'Content-Type:
  // application/json' (see axiosClient.js). If we don't override it
  // here, axios sees "the header says JSON" and silently converts our
  // FormData into a JSON string instead of sending it as a real
  // multipart upload - the file's bytes never actually leave the
  // browser, and the backend fails to parse it. Setting it explicitly
  // per-request fixes this; axios still fills in the correct
  // multipart boundary automatically because the body is a real
  // FormData object.
  return axiosClient.post('/admin/uploads/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
}
