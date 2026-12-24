import axiosClient from './axiosClient';

export function submitContactForm(payload) {
  return axiosClient.post('/contact', payload);
}
