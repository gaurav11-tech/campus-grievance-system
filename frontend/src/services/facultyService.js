import api from './api';

export const facultyService = {
  async getActiveFaculty(params = {}) {
    // Accepts departmentId or { category, departmentId }
    const queryParams = {};
    if (typeof params === 'object' && params !== null) {
      if (params.category) queryParams.category = params.category;
      if (params.departmentId) queryParams.departmentId = params.departmentId;
    } else if (params) {
      queryParams.departmentId = params;
    }
    const response = await api.get('/faculty/active', { params: queryParams });
    return response.data;
  },

  async getAllFaculty(params = {}) {
    const queryParams = {};
    if (params) {
      if (params.category && params.category !== 'ALL') queryParams.category = params.category;
      if (params.departmentId && params.departmentId !== 'ALL') queryParams.departmentId = params.departmentId;
      if (params.isActive !== undefined && params.isActive !== 'ALL') queryParams.isActive = params.isActive;
      if (params.search) queryParams.search = params.search;
    }
    const response = await api.get('/admin/faculty', { params: queryParams });
    return response.data;
  },

  async getNextFacultyId(category, departmentId) {
    const params = {};
    if (category) params.category = category;
    if (departmentId) params.departmentId = departmentId;
    const response = await api.get('/admin/faculty/next-id', { params });
    return response.data;
  },

  async getFacultyById(id) {
    const response = await api.get(`/admin/faculty/${id}`);
    return response.data;
  },

  async createFaculty(data) {
    const response = await api.post('/admin/faculty', data);
    return response.data;
  },

  async updateFaculty(id, data) {
    const response = await api.put(`/admin/faculty/${id}`, data);
    return response.data;
  },

  async toggleFacultyStatus(id, isActive) {
    const response = await api.patch(`/admin/faculty/${id}/status`, null, {
      params: { isActive }
    });
    return response.data;
  }
};

export default facultyService;
