import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import complaintService from '../../services/complaintService';
import StatusBadge from '../../components/common/StatusBadge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import ErrorMessage from '../../components/common/ErrorMessage';
import ProcessComplaintModal from './ProcessComplaintModal';
import { Search, ShieldAlert, CheckCircle2, Clock, Wrench, Eye, UserCheck } from 'lucide-react';

const StaffDashboard = () => {
  const { user } = useAuth();
  const [complaints, setComplaints] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [selectedComplaint, setSelectedComplaint] = useState(null);
  const [modalInitialTab, setModalInitialTab] = useState('status');

  const fetchComplaints = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await complaintService.getStaffDepartmentComplaints();
      setComplaints(res.data || []);
    } catch (err) {
      console.error('Failed to load department complaints', err);
      setError(err.response?.data?.message || 'Failed to load department complaints');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchComplaints();
  }, []);

  const handleStatusUpdateSuccess = (updatedItem) => {
    setComplaints((prev) =>
      prev.map((item) => (item.id === updatedItem.id ? updatedItem : item))
    );
  };

  const filteredComplaints = complaints.filter((item) => {
    const matchesSearch =
      item.ticketNumber?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      item.title?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      item.studentName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      (item.facultyName && item.facultyName.toLowerCase().includes(searchTerm.toLowerCase())) ||
      (item.facultyCode && item.facultyCode.toLowerCase().includes(searchTerm.toLowerCase()));

    const matchesStatus = statusFilter === 'ALL' || item.status === statusFilter;

    return matchesSearch && matchesStatus;
  });

  const assignedCount = complaints.filter((c) => c.status === 'ASSIGNED').length;
  const inProgressCount = complaints.filter((c) => c.status === 'IN_PROGRESS').length;
  const resolvedCount = complaints.filter((c) => c.status === 'RESOLVED').length;
  const escalatedCount = complaints.filter((c) => c.isEscalated).length;

  if (loading) {
    return <LoadingSpinner message="Loading department grievances..." />;
  }

  return (
    <div className="page-container">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h1>Staff Department Dashboard</h1>
          <p className="subtitle">
            Restricted Department View: <strong>{user?.departmentName || 'Department Staff'}</strong>
          </p>
        </div>
      </div>

      {error && <ErrorMessage message={error} onRetry={fetchComplaints} />}

      {/* Metric Cards */}
      <div className="grid-stats">
        <div className="stat-card">
          <div className="stat-icon" style={{ backgroundColor: 'rgba(168, 85, 247, 0.15)', color: '#a855f7' }}>
            <Clock size={24} />
          </div>
          <div className="stat-info">
            <div className="stat-value">{assignedCount}</div>
            <div className="stat-label">Newly Assigned</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon" style={{ backgroundColor: 'rgba(245, 158, 11, 0.15)', color: '#f59e0b' }}>
            <Wrench size={24} />
          </div>
          <div className="stat-info">
            <div className="stat-value">{inProgressCount}</div>
            <div className="stat-label">In-Progress</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon" style={{ backgroundColor: 'rgba(16, 185, 129, 0.15)', color: '#10b981' }}>
            <CheckCircle2 size={24} />
          </div>
          <div className="stat-info">
            <div className="stat-value">{resolvedCount}</div>
            <div className="stat-label">Resolved</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon" style={{ backgroundColor: 'rgba(244, 63, 94, 0.15)', color: '#f43f5e' }}>
            <ShieldAlert size={24} />
          </div>
          <div className="stat-info">
            <div className="stat-value">{escalatedCount}</div>
            <div className="stat-label">SLA Escalated</div>
          </div>
        </div>
      </div>

      {/* Filter Bar */}
      <div className="filter-bar card" style={{ padding: '1rem 1.25rem', marginBottom: '1.5rem' }}>
        <div className="search-box">
          <Search size={18} className="search-icon" />
          <input
            type="text"
            className="form-control"
            placeholder="Search ticket #, student, title, staff member..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
        </div>

        <select
          className="form-control"
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
          style={{ width: '180px' }}
        >
          <option value="ALL">All Statuses</option>
          <option value="ASSIGNED">ASSIGNED</option>
          <option value="IN_PROGRESS">IN_PROGRESS</option>
          <option value="RESOLVED">RESOLVED</option>
          <option value="ESCALATED">ESCALATED</option>
        </select>
      </div>

      {/* Complaints Table */}
      <div className="card">
        {filteredComplaints.length === 0 ? (
          <div className="empty-state" style={{ padding: '2.5rem 1rem', textAlign: 'center', color: '#64748b' }}>
            <p>No complaints assigned to your department match the search query.</p>
          </div>
        ) : (
          <div className="table-container">
            <table className="table">
              <thead>
                <tr>
                  <th>Ticket #</th>
                  <th>Student</th>
                  <th>Assigned Staff</th>
                  <th>Title</th>
                  <th>Priority</th>
                  <th>Status</th>
                  <th>Submitted Date</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredComplaints.map((item) => (
                  <tr key={item.id}>
                    <td>
                      <Link
                        to={`/student/complaints/${item.id}`}
                        style={{ fontWeight: 700, color: 'var(--primary)', textDecoration: 'none' }}
                      >
                        {item.ticketNumber}
                      </Link>
                    </td>
                    <td>
                      <div style={{ fontWeight: 600 }}>{item.studentName}</div>
                      <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>{item.studentEmail}</div>
                    </td>
                    <td>
                      {item.facultyName ? (
                        <span style={{ fontSize: '0.8rem', background: 'rgba(99, 102, 241, 0.1)', color: 'var(--primary)', padding: '0.2rem 0.4rem', borderRadius: '4px', fontWeight: 600, display: 'inline-flex', alignItems: 'center', gap: '0.2rem' }}>
                          👤 {item.facultyName}
                        </span>
                      ) : (
                        <span style={{ fontSize: '0.78rem', color: 'var(--text-muted)', fontStyle: 'italic' }}>
                          Unassigned
                        </span>
                      )}
                    </td>
                    <td style={{ fontWeight: 600 }}>{item.title}</td>
                    <td><StatusBadge priority={item.priority} /></td>
                    <td><StatusBadge status={item.status} /></td>
                    <td>{new Date(item.createdAt).toLocaleDateString()}</td>
                    <td>
                      <div style={{ display: 'flex', gap: '0.35rem', alignItems: 'center', flexWrap: 'wrap' }}>
                        <Link
                          to={`/student/complaints/${item.id}`}
                          className="btn btn-secondary btn-sm"
                          style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem', padding: '0.25rem 0.5rem', fontSize: '0.78rem' }}
                        >
                          <Eye size={14} />
                          <span>Timeline</span>
                        </Link>
                        <button
                          onClick={() => {
                            setSelectedComplaint(item);
                            setModalInitialTab('faculty');
                          }}
                          className="btn btn-secondary btn-sm"
                          style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem', padding: '0.25rem 0.5rem', fontSize: '0.78rem' }}
                        >
                          <UserCheck size={14} />
                          <span>{item.facultyName ? 'Reassign' : 'Assign'}</span>
                        </button>
                        {item.status !== 'RESOLVED' && (
                          <button
                            onClick={() => {
                              setSelectedComplaint(item);
                              setModalInitialTab('status');
                            }}
                            className="btn btn-primary btn-sm"
                            style={{ padding: '0.25rem 0.5rem', fontSize: '0.78rem' }}
                          >
                            Process Status
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Process Complaint Modal */}
      {selectedComplaint && (
        <ProcessComplaintModal
          complaint={selectedComplaint}
          initialTab={modalInitialTab}
          onClose={() => setSelectedComplaint(null)}
          onSuccess={handleStatusUpdateSuccess}
        />
      )}
    </div>
  );
};

export default StaffDashboard;
