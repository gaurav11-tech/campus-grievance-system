import api from './api';

export const complaintService = {
  async createComplaint(formData) {
    const response = await api.post('/student/complaints', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data;
  },

  async getStudentComplaints() {
    const response = await api.get('/student/complaints');
    return response.data;
  },

  async getComplaintById(id) {
    const response = await api.get(`/complaints/${id}`);
    return response.data;
  },

  async getComplaintHistory(id) {
    const response = await api.get(`/complaints/${id}/history`);
    return response.data;
  },

  async getComplaintUpdates(id) {
    const response = await api.get(`/complaints/${id}/updates`);
    return response.data;
  },

  async addStaffUpdate(id, { message, updateType, isInternal, files }) {
    if (files && files.length > 0) {
      const formData = new FormData();
      formData.append('message', message);
      if (updateType) formData.append('updateType', updateType);
      if (isInternal !== undefined) formData.append('isInternal', isInternal);
      for (let i = 0; i < files.length; i++) {
        formData.append('files', files[i]);
      }

      const response = await api.post(`/staff/complaints/${id}/updates`, formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });
      return response.data;
    } else {
      const response = await api.post(`/staff/complaints/${id}/updates`, {
        message,
        updateType: updateType || (isInternal ? 'INTERNAL_NOTE' : 'PUBLIC_UPDATE'),
        isInternal: isInternal || false,
      });
      return response.data;
    }
  },

  async getStaffDepartmentComplaints() {
    const response = await api.get('/staff/complaints');
    return response.data;
  },

  async updateComplaintStatus(id, status, resolutionRemarks) {
    const response = await api.put(`/staff/complaints/${id}/status`, {
      status,
      resolutionRemarks,
    });
    return response.data;
  },

  async getAllComplaintsForAdmin() {
    const response = await api.get('/admin/complaints');
    return response.data;
  },

  async getEscalatedComplaints() {
    const response = await api.get('/admin/escalated');
    return response.data;
  },

  async assignFaculty(id, facultyId, remarks) {
    const response = await api.patch(`/complaints/${id}/assign-faculty`, {
      facultyId: facultyId ? Number(facultyId) : null,
      remarks: remarks || null,
    });
    return response.data;
  },

  async getCategories() {
    const response = await api.get('/categories');
    return response.data;
  }
};

export default complaintService;
