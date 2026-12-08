import api from './api';

export const authService = {
  async login(email, password) {
    const response = await api.post('/auth/login', { email, password });
    return response.data;
  },

  async register(registerData) {
    const response = await api.post('/auth/register', registerData);
    return response.data;
  },

  async verifyRegistrationOtp(email, otp) {
    const response = await api.post('/auth/verify-registration-otp', { email, otp });
    return response.data;
  },

  async resendRegistrationOtp(email) {
    const response = await api.post('/auth/resend-registration-otp', { email });
    return response.data;
  },

  async forgotPassword(email) {
    const response = await api.post('/auth/forgot-password', { email });
    return response.data;
  },

  async verifyResetOtp(email, otp) {
    const response = await api.post('/auth/verify-reset-otp', { email, otp });
    return response.data;
  },

  async resendResetOtp(email) {
    const response = await api.post('/auth/resend-reset-otp', { email });
    return response.data;
  },

  async resetPassword(email, resetToken, newPassword) {
    const response = await api.post('/auth/reset-password', { email, resetToken, newPassword });
    return response.data;
  },

  async getCurrentUser() {
    const response = await api.get('/auth/me');
    return response.data;
  }
};

export default authService;
