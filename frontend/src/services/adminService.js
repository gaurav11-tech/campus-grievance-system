import api from './api';

export const adminService = {
  async getAnalyticsSummary(fromDate, toDate) {
    const params = {};
    if (fromDate) params.fromDate = fromDate;
    if (toDate) params.toDate = toDate;
    const response = await api.get('/admin/analytics/summary', { params });
    return response.data;
  },

  async getDashboardStats() {
    const response = await api.get('/admin/dashboard');
    return response.data;
  },

  async triggerSlaEscalation() {
    const response = await api.post('/admin/escalate-now');
    return response.data;
  },

  async getAllUsers() {
    const response = await api.get('/admin/users');
    return response.data;
  },

  async getDepartments() {
    const response = await api.get('/departments');
    return response.data;
  },

  async createDepartment(departmentData) {
    const response = await api.post('/departments', departmentData);
    return response.data;
  },

  async updateStudentProfile(id, profileData) {
    const response = await api.put(`/admin/users/${id}`, profileData);
    return response.data;
  },

  async toggleUserStatus(id, isActive) {
    const response = await api.patch(`/admin/users/${id}/status`, { isActive });
    return response.data;
  }
};

export default adminService;
