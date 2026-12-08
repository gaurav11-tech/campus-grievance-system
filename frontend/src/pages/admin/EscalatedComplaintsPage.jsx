import React, { useState, useEffect } from 'react';
import complaintService from '../../services/complaintService';
import StatusBadge from '../../components/common/StatusBadge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import ErrorMessage from '../../components/common/ErrorMessage';
import { AlertTriangle } from 'lucide-react';

const EscalatedComplaintsPage = () => {
  const [escalated, setEscalated] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchEscalated = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await complaintService.getEscalatedComplaints();
      setEscalated(res.data || []);
    } catch (err) {
      console.error('Failed to fetch escalated complaints', err);
      setError(err.response?.data?.message || 'Failed to fetch escalated complaints');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchEscalated();
  }, []);

  if (loading) {
    return <LoadingSpinner message="Loading SLA escalated grievances..." />;
  }

  return (
    <div className="page-container">
      <div style={{ marginBottom: '1.5rem' }}>
        <h1 style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
          <AlertTriangle style={{ color: '#ef4444' }} />
          SLA Escalated Complaints Monitor
        </h1>
        <p className="subtitle">
          Overdue complaints automatically escalated due to exceeding SLA resolution deadlines
        </p>
      </div>

      {error && <ErrorMessage message={error} onRetry={fetchEscalated} />}

      <div className="card">
        {escalated.length === 0 ? (
          <div className="empty-state" style={{ padding: '2.5rem 1rem', textAlign: 'center', color: '#64748b' }}>
            <p>🎉 Excellent! No complaints are currently overdue or escalated.</p>
          </div>
        ) : (
          <div className="table-container">
            <table className="table">
              <thead>
                <tr>
                  <th>Ticket #</th>
                  <th>Student</th>
                  <th>Department</th>
                  <th>Title</th>
                  <th>Escalated At</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {escalated.map((item) => (
                  <tr key={item.id}>
                    <td style={{ fontWeight: 700, color: '#ef4444' }}>{item.ticketNumber}</td>
                    <td>
                      <div style={{ fontWeight: 600 }}>{item.studentName}</div>
                      <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>{item.studentEmail}</div>
                    </td>
                    <td style={{ fontWeight: 600 }}>{item.departmentName}</td>
                    <td style={{ fontWeight: 600 }}>{item.title}</td>
                    <td>{item.escalatedAt ? new Date(item.escalatedAt).toLocaleString() : 'N/A'}</td>
                    <td><StatusBadge status={item.status} /></td>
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

export default EscalatedComplaintsPage;
