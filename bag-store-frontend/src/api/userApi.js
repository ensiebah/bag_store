import axiosClient from './axiosClient';

// Matches UserController.java.
export function fetchMe() {
  return axiosClient.get('/users/me');
}

export function updateProfile(payload) {
  return axiosClient.patch('/users/me', payload);
}
