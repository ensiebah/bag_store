import axiosClient from './axiosClient';

// عمومی هستند - نیازی به لاگین نیست تا کسی بتواند قبل از ثبت‌نام هم
// مدل‌ها را ببیند و بازی کند. مطابق CustomizationController.java.
export function fetchCustomizationModels() {
  return axiosClient.get('/customization/models');
}

export function fetchCustomizationModel(slug) {
  return axiosClient.get(`/customization/models/${slug}`);
}
