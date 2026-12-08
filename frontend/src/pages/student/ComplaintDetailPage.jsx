import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import complaintService from '../../services/complaintService';
import feedbackService from '../../services/feedbackService';
import StatusBadge from '../../components/common/StatusBadge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import ErrorMessage from '../../components/common/ErrorMessage';
import ComplaintTimeline from '../../components/common/ComplaintTimeline';
import ProcessComplaintModal from '../staff/ProcessComplaintModal';
import { useNotification } from '../../context/NotificationContext';
import { useAuth } from '../../context/AuthContext';
import { ArrowLeft, Star, CheckCircle2, AlertTriangle, Image as ImageIcon, UserCheck } from 'lucide-react';

const ComplaintDetailPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { addToast } = useNotification();
  const { user } = useAuth();

  const [complaint, setComplaint] = useState(null);
  const [history, setHistory] = useState([]);
  const [updates, setUpdates] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showAssignModal, setShowAssignModal] = useState(false);

  const [showFeedbackModal, setShowFeedbackModal] = useState(false);
  const [rating, setRating] = useState(5);
  const [comments, setComments] = useState('');
  const [submittingFeedback, setSubmittingFeedback] = useState(false);

  const fetchUpdates = async () => {
    try {
      const updatesRes = await complaintService.getComplaintUpdates(id);
      setUpdates(updatesRes.data || []);
    } catch (err) {
      console.error('Failed to refresh updates', err);
    }
  };

  const fetchData = async () => {
    setLoading(true);
    setError(null);
    try {
      const [complaintRes, historyRes, updatesRes] = await Promise.all([
        complaintService.getComplaintById(id),
        complaintService.getComplaintHistory(id),
        complaintService.getComplaintUpdates(id),
      ]);

      setComplaint(complaintRes.data);
      setHistory(historyRes.data || []);
      setUpdates(updatesRes.data || []);
    } catch (err) {
      console.error('Failed to load complaint details', err);
      setError(err.response?.data?.message || 'Failed to fetch complaint details');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [id]);

  const handleFeedbackSubmit = async (e) => {
    e.preventDefault();
    setSubmittingFeedback(true);
    try {
      const res = await feedbackService.submitFeedback(id, rating, comments);

      addToast('Thank you for your rating and feedback!', 'success');
      setComplaint({ ...complaint, feedback: res.data });
      setShowFeedbackModal(false);
    } catch (err) {
      const errorMsg = err.response?.data?.message || 'Failed to submit feedback';
      addToast(errorMsg, 'error');
    } finally {
      setSubmittingFeedback(false);
    }
  };

  if (loading) {
    return <LoadingSpinner message="Loading grievance details..." />;
  }

  if (error) {
    return (
      <div className="page-container">
        <button onClick={() => navigate(-1)} className="btn btn-secondary btn-sm" style={{ marginBottom: '1.5rem', display: 'inline-flex', alignItems: 'center', gap: '0.4rem' }}>
          <ArrowLeft size={16} />
          <span>Back</span>
        </button>
        <ErrorMessage message={error} onRetry={fetchData} />
      </div>
    );
  }

  if (!complaint) {
    return (
      <div className="page-container">
        <button onClick={() => navigate(-1)} className="btn btn-secondary btn-sm" style={{ marginBottom: '1.5rem', display: 'inline-flex', alignItems: 'center', gap: '0.4rem' }}>
          <ArrowLeft size={16} />
          <span>Back</span>
        </button>
        <div className="card" style={{ padding: '2rem', textAlign: 'center', color: '#64748b' }}>
          <p>Complaint not found.</p>
        </div>
      </div>
    );
  }

  const backendBaseUrl = import.meta.env.VITE_API_BASE_URL?.replace('/api', '') || 'http://localhost:8081';

  return (
    <div className="page-container">
      <button onClick={() => navigate(-1)} className="btn btn-secondary btn-sm" style={{ marginBottom: '1.5rem', display: 'inline-flex', alignItems: 'center', gap: '0.4rem' }}>
        <ArrowLeft size={16} />
        <span>Back to List</span>
      </button>

      <div className="grid-2col">
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
          <div className="card">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '1rem', flexWrap: 'wrap', gap: '0.5rem' }}>
              <div>
                <div style={{ fontSize: '0.85rem', color: 'var(--primary)', fontWeight: 700 }}>
                  TICKET #{complaint.ticketNumber}
                </div>
                <h1 style={{ fontSize: '1.5rem', margin: '0.25rem 0 0.5rem 0' }}>{complaint.title}</h1>
              </div>
              <StatusBadge status={complaint.status} />
            </div>

            <div style={{ display: 'flex', gap: '1.5rem', flexWrap: 'wrap', marginBottom: '1.5rem', fontSize: '0.85rem', color: 'var(--text-muted)', alignItems: 'center' }}>
              <div>Category: <strong style={{ color: 'var(--text-main)' }}>{complaint.categoryName}</strong></div>
              {complaint.subtype && (
                <div>Subtype: <strong style={{ color: complaint.subtype === 'Complaint Against Faculty' ? '#f87171' : 'var(--text-main)', background: complaint.subtype === 'Complaint Against Faculty' ? 'rgba(239, 68, 68, 0.15)' : 'transparent', padding: '0.2rem 0.4rem', borderRadius: '4px' }}>{complaint.subtype}</strong></div>
              )}
              <div>Assigned Dept: <strong style={{ color: 'var(--text-main)' }}>{complaint.departmentName}</strong></div>
              <div>
                Assigned Faculty: {complaint.facultyName ? (
                  <strong style={{ color: 'var(--primary)', background: 'rgba(99, 102, 241, 0.1)', padding: '0.2rem 0.5rem', borderRadius: 'var(--radius-sm)' }}>
                    👤 {complaint.facultyName} ({complaint.facultyCode || complaint.facultyDesignation})
                  </strong>
                ) : (
                  <strong style={{ color: 'var(--text-muted)', fontStyle: 'italic' }}>Not assigned</strong>
                )}
                {(user?.role === 'STAFF' || user?.role === 'ADMIN') && (
                  <button
                    onClick={() => setShowAssignModal(true)}
                    className="btn btn-secondary btn-sm"
                    style={{ marginLeft: '0.5rem', padding: '0.15rem 0.45rem', fontSize: '0.75rem', display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}
                  >
                    <UserCheck size={13} />
                    <span>{complaint.facultyName ? 'Reassign' : 'Assign Staff'}</span>
                  </button>
                )}
              </div>
              <div>Priority: <StatusBadge priority={complaint.priority} /></div>
              <div>Date: <strong style={{ color: 'var(--text-main)' }}>{new Date(complaint.createdAt).toLocaleString()}</strong></div>
            </div>

            {complaint.subtype === 'Complaint Against Faculty' && (
              <div style={{
                background: 'rgba(239, 68, 68, 0.1)',
                border: '1px solid rgba(239, 68, 68, 0.3)',
                padding: '0.85rem 1rem',
                borderRadius: 'var(--radius-sm)',
                marginBottom: '1.5rem',
                display: 'flex',
                alignItems: 'center',
                gap: '0.75rem',
                color: '#f87171'
              }}>
                <AlertTriangle size={20} />
                <div>
                  <strong>Faculty Grievance:</strong> This academic complaint is filed against faculty member <strong>{complaint.facultyName}</strong> ({complaint.facultyDesignation || 'Faculty'}, {complaint.facultyEmail || 'No email'}).
                </div>
              </div>
            )}

            {complaint.isEscalated && (
              <div style={{
                background: 'rgba(244, 63, 94, 0.15)',
                border: '1px solid rgba(244, 63, 94, 0.4)',
                padding: '0.85rem 1rem',
                borderRadius: 'var(--radius-sm)',
                marginBottom: '1.5rem',
                display: 'flex',
                alignItems: 'center',
                gap: '0.75rem',
                color: '#fb7185'
              }}>
                <AlertTriangle size={22} />
                <div>
                  <strong>SLA Escalation Alert:</strong> This complaint exceeded the configured resolution SLA limit and was automatically escalated to Senior Authority on {new Date(complaint.escalatedAt).toLocaleString()}.
                </div>
              </div>
            )}

            <div style={{ marginBottom: '1.5rem' }}>
              <h3 style={{ fontSize: '1rem', color: 'var(--text-muted)', marginBottom: '0.5rem' }}>Description</h3>
              <div style={{ background: 'var(--bg-input)', padding: '1rem', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border-color)', whiteSpace: 'pre-wrap' }}>
                {complaint.description}
              </div>
            </div>

            {complaint.attachmentUrl && (
              <div style={{ marginBottom: '1.5rem' }}>
                <h3 style={{ fontSize: '1rem', color: 'var(--text-muted)', marginBottom: '0.5rem', display: 'flex', alignItems: 'center', gap: '0.35rem' }}>
                  <ImageIcon size={16} /> Attached Complaint Photo
                </h3>
                <a href={`${backendBaseUrl}${complaint.attachmentUrl}`} target="_blank" rel="noopener noreferrer">
                  <img
                    src={`${backendBaseUrl}${complaint.attachmentUrl}`}
                    alt="Complaint attachment"
                    style={{ maxWidth: '100%', maxHeight: '300px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border-color)' }}
                  />
                </a>
              </div>
            )}

            {complaint.status === 'RESOLVED' && (
              <div style={{
                background: 'rgba(16, 185, 129, 0.1)',
                border: '1px solid rgba(16, 185, 129, 0.3)',
                padding: '1.25rem',
                borderRadius: 'var(--radius-sm)',
                marginTop: '1.5rem'
              }}>
                <h3 style={{ color: 'var(--accent-emerald)', display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem' }}>
                  <CheckCircle2 size={20} /> Resolution Information
                </h3>
                <p style={{ fontSize: '0.95rem', marginBottom: '0.5rem' }}>{complaint.resolutionRemarks || 'Complaint has been resolved by department staff.'}</p>
                <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                  Resolved on: {new Date(complaint.resolvedAt).toLocaleString()}
                </div>

                {complaint.feedback ? (
                  <div style={{ marginTop: '1rem', paddingTop: '1rem', borderTop: '1px solid rgba(16, 185, 129, 0.2)' }}>
                    <div style={{ fontWeight: 600, color: 'var(--text-main)', marginBottom: '0.35rem' }}>
                      Your Submitted Feedback:
                    </div>
                    <div style={{ display: 'flex', gap: '0.25rem', color: '#f59e0b', marginBottom: '0.35rem' }}>
                      {[1, 2, 3, 4, 5].map((s) => (
                        <Star key={s} size={16} fill={s <= complaint.feedback.rating ? '#f59e0b' : 'none'} />
                      ))}
                      <span style={{ marginLeft: '0.5rem', fontSize: '0.85rem', color: 'var(--text-main)' }}>
                        ({complaint.feedback.rating} / 5 Stars)
                      </span>
                    </div>
                    {complaint.feedback.comments && (
                      <p style={{ fontStyle: 'italic', fontSize: '0.85rem', color: 'var(--text-muted)' }}>
                        "{complaint.feedback.comments}"
                      </p>
                    )}
                  </div>
                ) : (
                  <button
                    onClick={() => setShowFeedbackModal(true)}
                    className="btn btn-success btn-sm"
                    style={{ marginTop: '1rem', display: 'inline-flex', alignItems: 'center', gap: '0.4rem' }}
                  >
                    <Star size={16} />
                    <span>Rate Resolution Quality</span>
                  </button>
                )}
              </div>
            )}
          </div>
        </div>

        <div>
          <div className="card">
            <h3>Complaint Timeline & Live Progress</h3>
            <p className="subtitle" style={{ fontSize: '0.85rem' }}>
              {user?.role === 'STUDENT'
                ? 'Chronological history of status updates and public progress reports'
                : 'Full audit trail of status transitions, public updates, and internal staff notes'}
            </p>
            <ComplaintTimeline
              history={history}
              updates={updates}
              complaintId={id}
              currentUser={user}
              onUpdateAdded={fetchUpdates}
            />
          </div>
        </div>
      </div>

      {showFeedbackModal && (
        <div className="modal-overlay">
          <div className="modal-content">
            <h2>Rate Resolution Satisfaction</h2>
            <p className="subtitle">Provide feedback on how well your complaint was resolved</p>

            <form onSubmit={handleFeedbackSubmit}>
              <div className="form-group">
                <label className="form-label">Rating (1 to 5 Stars)</label>
                <div className="star-rating">
                  {[1, 2, 3, 4, 5].map((star) => (
                    <span
                      key={star}
                      className={star <= rating ? 'star-active' : ''}
                      onClick={() => setRating(star)}
                    >
                      ★
                    </span>
                  ))}
                </div>
              </div>

              <div className="form-group">
                <label className="form-label">Comments / Remarks (Optional)</label>
                <textarea
                  className="form-control"
                  placeholder="Tell us if you are satisfied with the action taken..."
                  value={comments}
                  onChange={(e) => setComments(e.target.value)}
                ></textarea>
              </div>

              <div style={{ display: 'flex', gap: '0.75rem', justifyContent: 'flex-end', marginTop: '1.5rem' }}>
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setShowFeedbackModal(false)}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={submittingFeedback}
                >
                  {submittingFeedback ? 'Submitting...' : 'Submit Feedback'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {showAssignModal && (
        <ProcessComplaintModal
          complaint={complaint}
          initialTab="faculty"
          onClose={() => setShowAssignModal(false)}
          onSuccess={(updated) => {
            setComplaint(updated);
            fetchUpdates();
          }}
        />
      )}
    </div>
  );
};

export default ComplaintDetailPage;
