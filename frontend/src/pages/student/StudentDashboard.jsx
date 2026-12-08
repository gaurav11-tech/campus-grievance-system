import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import complaintService from '../../services/complaintService';
import StatusBadge from '../../components/common/StatusBadge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import ErrorMessage from '../../components/common/ErrorMessage';
import { FilePlus, ListFilter, CheckCircle2, Clock, AlertCircle, Eye } from 'lucide-react';

const StudentDashboard = () => {
  const [complaints, setComplaints] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchComplaints = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await complaintService.getStudentComplaints();
      setComplaints(res.data || []);
    } catch (err) {
      console.error('Failed to load complaints', err);
      setError(err.response?.data?.message || 'Failed to load complaints. Please check your backend connection.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchComplaints();
  }, []);

  const total = complaints.length;
  const inProgress = complaints.filter((c) => c.status === 'IN_PROGRESS' || c.status === 'ASSIGNED').length;
  const resolved = complaints.filter((c) => c.status === 'RESOLVED').length;
  const escalated = complaints.filter((c) => c.isEscalated).length;

  if (loading) {
    return <LoadingSpinner message="Loading student dashboard..." />;
  }

  return (
    <div className="page-container">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h1>Student Grievance Dashboard</h1>
          <p className="subtitle">Submit and track your campus complaints with SLA accountability</p>
        </div>
        <Link to="/student/create-complaint" className="btn btn-primary">
          <FilePlus size={18} />
          <span>New Complaint</span>
        </Link>
      </div>

      {error && <ErrorMessage message={error} onRetry={fetchComplaints} />}

      {/* Metric Cards */}
      <div className="grid-stats">
        <div className="stat-card">
          <div className="stat-icon" style={{ backgroundColor: 'rgba(99, 102, 241, 0.15)', color: '#6366f1' }}>
            <ListFilter size={24} />
          </div>
          <div className="stat-info">
            <div className="stat-value">{total}</div>
            <div className="stat-label">Total Submitted</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon" style={{ backgroundColor: 'rgba(245, 158, 11, 0.15)', color: '#f59e0b' }}>
            <Clock size={24} />
          </div>
          <div className="stat-info">
            <div className="stat-value">{inProgress}</div>
            <div className="stat-label">In-Progress / Assigned</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon" style={{ backgroundColor: 'rgba(16, 185, 129, 0.15)', color: '#10b981' }}>
            <CheckCircle2 size={24} />
          </div>
          <div className="stat-info">
            <div className="stat-value">{resolved}</div>
            <div className="stat-label">Resolved</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon" style={{ backgroundColor: 'rgba(244, 63, 94, 0.15)', color: '#f43f5e' }}>
            <AlertCircle size={24} />
          </div>
          <div className="stat-info">
            <div className="stat-value">{escalated}</div>
            <div className="stat-label">Overdue Escalations</div>
          </div>
        </div>
      </div>

      {/* Recent Complaints Table */}
      <div className="card">
        <h3 style={{ marginBottom: '1rem' }}>Recent Submitted Complaints</h3>
        {complaints.length === 0 ? (
          <div className="empty-state" style={{ padding: '2.5rem 1rem', textAlign: 'center' }}>
            <p style={{ color: '#64748b', fontSize: '0.95rem' }}>You haven't submitted any grievances yet.</p>
            <Link to="/student/create-complaint" className="btn btn-primary btn-sm" style={{ marginTop: '1rem', display: 'inline-flex', alignItems: 'center', gap: '0.5rem' }}>
              <FilePlus size={16} /> Submit First Complaint
            </Link>
          </div>
        ) : (
          <div className="table-container">
            <table className="table">
              <thead>
                <tr>
                  <th>Ticket #</th>
                  <th>Title</th>
                  <th>Category</th>
                  <th>Assigned Dept</th>
                  <th>Status</th>
                  <th>Priority</th>
                  <th>Submitted Date</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {complaints.slice(0, 5).map((item) => (
                  <tr key={item.id}>
                    <td style={{ fontWeight: 700, color: 'var(--primary)' }}>{item.ticketNumber}</td>
                    <td style={{ fontWeight: 600 }}>{item.title}</td>
                    <td>{item.categoryName}</td>
                    <td>{item.departmentName}</td>
                    <td><StatusBadge status={item.status} /></td>
                    <td><StatusBadge priority={item.priority} /></td>
                    <td>{new Date(item.createdAt).toLocaleDateString()}</td>
                    <td>
                      <Link to={`/student/complaints/${item.id}`} className="btn btn-secondary btn-sm" style={{ display: 'inline-flex', alignItems: 'center', gap: '4px' }}>
                        <Eye size={14} />
                        <span>View</span>
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default StudentDashboard;
