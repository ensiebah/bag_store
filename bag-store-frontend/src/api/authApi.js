import axiosClient from './axiosClient';

// These map 1:1 to AuthController.java on the backend:
//   POST /api/auth/register -> LoginResponse (token + user info)
//   POST /api/auth/login    -> LoginResponse
//   GET  /api/auth/me       -> UserResponse (requires JWT)
export function registerRequest({ firstName, lastName, email, phone, password }) {
  return axiosClient.post('/auth/register', {
    firstName,
    lastName,
    email,
    phone,
    password,
  });
}

export function loginRequest({ email, password }) {
  return axiosClient.post('/auth/login', { email, password });
}

export function fetchCurrentUser() {
  return axiosClient.get('/auth/me');
}

export function forgotPassword(email) {
  return axiosClient.post('/auth/forgot-password', { email });
}

export function resetPassword({ token, newPassword }) {
  return axiosClient.post('/auth/reset-password', { token, newPassword });
}

export function verifyEmail(token) {
  return axiosClient.get('/auth/verify-email', { params: { token } });
}

export function resendVerificationEmail() {
  return axiosClient.post('/auth/resend-verification');
}
