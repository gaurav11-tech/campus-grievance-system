import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import complaintService from '../../services/complaintService';
import StatusBadge from '../../components/common/StatusBadge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import ErrorMessage from '../../components/common/ErrorMessage';
import ProcessComplaintModal from '../staff/ProcessComplaintModal';
import { Search, Eye, UserCheck } from 'lucide-react';

const AllComplaintsPage = () => {
  const [complaints, setComplaints] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [selectedComplaint, setSelectedComplaint] = useState(null);

  const fetchComplaints = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await complaintService.getAllComplaintsForAdmin();
      setComplaints(res.data || []);
    } catch (err) {
      console.error('Failed to load all complaints', err);
      setError(err.response?.data?.message || 'Failed to load all complaints');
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

  const filtered = complaints.filter((item) => {
    const matchesSearch =
      item.ticketNumber?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      item.title?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      item.studentName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      item.departmentName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      (item.facultyName && item.facultyName.toLowerCase().includes(searchTerm.toLowerCase())) ||
      (item.facultyCode && item.facultyCode.toLowerCase().includes(searchTerm.toLowerCase()));

    const matchesStatus = statusFilter === 'ALL' || item.status === statusFilter;
    return matchesSearch && matchesStatus;
  });

  if (loading) {
    return <LoadingSpinner message="Loading institution complaints list..." />;
  }

  return (
    <div className="page-container">
      <div style={{ marginBottom: '1.5rem' }}>
        <h1>All Institution Complaints</h1>
        <p className="subtitle">Complete Master Registry of Student Grievances across all Departments</p>
      </div>

      {error && <ErrorMessage message={error} onRetry={fetchComplaints} />}

      <div className="filter-bar card" style={{ padding: '1rem 1.25rem', marginBottom: '1.5rem' }}>
        <div className="search-box">
          <Search size={18} className="search-icon" />
          <input
            type="text"
            className="form-control"
            placeholder="Search ticket #, student, title, department, faculty..."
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
          <option value="RAISED">RAISED</option>
          <option value="ASSIGNED">ASSIGNED</option>
          <option value="IN_PROGRESS">IN_PROGRESS</option>
          <option value="RESOLVED">RESOLVED</option>
          <option value="ESCALATED">ESCALATED</option>
        </select>
      </div>

      <div className="card">
        {filtered.length === 0 ? (
          <div className="empty-state" style={{ padding: '2.5rem 1rem', textAlign: 'center', color: '#64748b' }}>
            <p>No complaints found matching the criteria.</p>
          </div>
        ) : (
          <div className="table-container">
            <table className="table">
              <thead>
                <tr>
                  <th>Ticket #</th>
                  <th>Student</th>
                  <th>Department / Category</th>
                  <th>Subtype</th>
                  <th>Targeted Faculty</th>
                  <th>Title</th>
                  <th>Priority</th>
                  <th>Status</th>
                  <th>Date</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((item) => (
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
                      <div style={{ fontWeight: 600 }}>{item.departmentName}</div>
                      <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>{item.categoryName}</div>
                    </td>
                    <td>
                      {item.subtype ? (
                        <span style={{
                          fontSize: '0.75rem',
                          background: item.subtype === 'Complaint Against Faculty' ? 'rgba(239, 68, 68, 0.15)' : 'rgba(148, 163, 184, 0.1)',
                          color: item.subtype === 'Complaint Against Faculty' ? '#f87171' : 'var(--text-muted)',
                          padding: '0.2rem 0.5rem',
                          borderRadius: '4px',
                          fontWeight: 600
                        }}>
                          {item.subtype}
                        </span>
                      ) : (
                        <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Standard</span>
                      )}
                    </td>
                    <td>
                      {item.facultyName ? (
                        <span style={{ fontSize: '0.8rem', background: 'rgba(99, 102, 241, 0.1)', color: 'var(--primary)', padding: '0.2rem 0.4rem', borderRadius: '4px', fontWeight: 600 }}>
                          👤 {item.facultyName} ({item.facultyCode || item.facultyDesignation})
                        </span>
                      ) : (
                        <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)', fontStyle: 'italic' }}>Unassigned</span>
                      )}
                    </td>
                    <td style={{ fontWeight: 600 }}>{item.title}</td>
                    <td><StatusBadge priority={item.priority} /></td>
                    <td><StatusBadge status={item.status} /></td>
                    <td>{new Date(item.createdAt).toLocaleDateString()}</td>
                    <td>
                      <div style={{ display: 'flex', gap: '0.35rem', alignItems: 'center' }}>
                        <Link
                          to={`/student/complaints/${item.id}`}
                          className="btn btn-secondary btn-sm"
                          style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem', padding: '0.25rem 0.5rem', fontSize: '0.78rem' }}
                        >
                          <Eye size={14} />
                          <span>Timeline</span>
                        </Link>
                        <button
                          onClick={() => setSelectedComplaint(item)}
                          className="btn btn-secondary btn-sm"
                          style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem', padding: '0.25rem 0.5rem', fontSize: '0.78rem' }}
                        >
                          <UserCheck size={14} />
                          <span>{item.facultyName ? 'Reassign' : 'Assign'}</span>
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {selectedComplaint && (
        <ProcessComplaintModal
          complaint={selectedComplaint}
          initialTab="faculty"
          onClose={() => setSelectedComplaint(null)}
          onSuccess={handleStatusUpdateSuccess}
        />
      )}
    </div>
  );
};

export default AllComplaintsPage;
