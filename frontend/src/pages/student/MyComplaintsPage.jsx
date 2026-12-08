import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import complaintService from '../../services/complaintService';
import StatusBadge from '../../components/common/StatusBadge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import ErrorMessage from '../../components/common/ErrorMessage';
import { Search, Eye, FilePlus } from 'lucide-react';

const MyComplaintsPage = () => {
  const [complaints, setComplaints] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [categoryFilter, setCategoryFilter] = useState('ALL');

  const fetchComplaints = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await complaintService.getStudentComplaints();
      setComplaints(res.data || []);
    } catch (err) {
      console.error('Failed to load complaints', err);
      setError(err.response?.data?.message || 'Failed to load complaints list');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchComplaints();
  }, []);

  const filteredComplaints = complaints.filter((item) => {
    const matchesSearch =
      item.ticketNumber?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      item.title?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      item.description?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      (item.facultyName && item.facultyName.toLowerCase().includes(searchTerm.toLowerCase()));

    const matchesStatus = statusFilter === 'ALL' || item.status === statusFilter;
    const matchesCategory = categoryFilter === 'ALL' || item.categoryName === categoryFilter;

    return matchesSearch && matchesStatus && matchesCategory;
  });

  if (loading) {
    return <LoadingSpinner message="Loading complaints list..." />;
  }

  return (
    <div className="page-container">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h1>My Submitted Complaints</h1>
          <p className="subtitle">Track real-time status history and resolution progress</p>
        </div>
        <Link to="/student/create-complaint" className="btn btn-primary" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.5rem' }}>
          <FilePlus size={18} />
          <span>New Complaint</span>
        </Link>
      </div>

      {error && <ErrorMessage message={error} onRetry={fetchComplaints} />}

      {/* Filter & Search Toolbar */}
      <div className="filter-bar card" style={{ padding: '1rem 1.25rem', marginBottom: '1.5rem' }}>
        <div className="search-box">
          <Search size={18} className="search-icon" />
          <input
            type="text"
            className="form-control"
            placeholder="Search by ticket number, title, staff member..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
        </div>

        <div style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap' }}>
          <select
            className="form-control"
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
            style={{ width: '160px' }}
          >
            <option value="ALL">All Statuses</option>
            <option value="RAISED">RAISED</option>
            <option value="ASSIGNED">ASSIGNED</option>
            <option value="IN_PROGRESS">IN PROGRESS</option>
            <option value="RESOLVED">RESOLVED</option>
            <option value="ESCALATED">ESCALATED</option>
          </select>

          <select
            className="form-control"
            value={categoryFilter}
            onChange={(e) => setCategoryFilter(e.target.value)}
            style={{ width: '170px' }}
          >
            <option value="ALL">All Categories</option>
            <option value="HOSTEL">HOSTEL</option>
            <option value="MESS">MESS</option>
            <option value="ACADEMIC">ACADEMIC</option>
            <option value="INFRASTRUCTURE">INFRASTRUCTURE</option>
            <option value="OTHER">OTHER</option>
          </select>
        </div>
      </div>

      {/* Complaints Table */}
      <div className="card">
        {filteredComplaints.length === 0 ? (
          <div className="empty-state" style={{ padding: '2.5rem 1rem', textAlign: 'center', color: '#64748b' }}>
            <p>No complaints match your criteria.</p>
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
                  <th>Assigned Faculty</th>
                  <th>Priority</th>
                  <th>Status</th>
                  <th>Submitted Date</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {filteredComplaints.map((item) => (
                  <tr key={item.id}>
                    <td style={{ fontWeight: 700, color: 'var(--primary)' }}>{item.ticketNumber}</td>
                    <td style={{ fontWeight: 600 }}>{item.title}</td>
                    <td>{item.categoryName}</td>
                    <td>{item.departmentName}</td>
                    <td>
                      {item.facultyName ? (
                        <span style={{ fontSize: '0.8rem', background: 'rgba(99, 102, 241, 0.1)', color: 'var(--primary)', padding: '0.2rem 0.4rem', borderRadius: '4px', fontWeight: 600 }}>
                          👤 {item.facultyName}
                        </span>
                      ) : (
                        <span style={{ fontSize: '0.78rem', color: 'var(--text-muted)', fontStyle: 'italic' }}>
                          Not assigned
                        </span>
                      )}
                    </td>
                    <td><StatusBadge priority={item.priority} /></td>
                    <td><StatusBadge status={item.status} /></td>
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

export default MyComplaintsPage;
