import api from './api';

export const feedbackService = {
  async submitFeedback(complaintId, rating, comments) {
    const response = await api.post(`/student/complaints/${complaintId}/feedback`, {
      rating,
      comments,
    });
    return response.data;
  }
};

export default feedbackService;
