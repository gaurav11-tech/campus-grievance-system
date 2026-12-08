import React from 'react';
import Badge from './Badge';
import AddUpdateForm from './AddUpdateForm';
import { Clock, User, MessageSquare, Lock, Eye, Paperclip, Image as ImageIcon, FileText, ArrowRight, RotateCcw } from 'lucide-react';

const formatFileSize = (bytes) => {
  if (!bytes || bytes === 0) return '';
  const k = 1024;
  const sizes = ['B', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return `(${(bytes / Math.pow(k, i)).toFixed(1)} ${sizes[i]})`;
};

const getFileIcon = (fileName) => {
  if (!fileName) return <FileText size={14} />;
  const ext = fileName.split('.').pop().toLowerCase();
  if (['jpg', 'jpeg', 'png', 'webp', 'gif'].includes(ext)) {
    return <ImageIcon size={14} style={{ color: '#38bdf8' }} />;
  }
  if (['pdf'].includes(ext)) {
    return <FileText size={14} style={{ color: '#f87171' }} />;
  }
  return <Paperclip size={14} style={{ color: '#a78bfa' }} />;
};

const ComplaintTimeline = ({ history = [], updates = [], complaintId, currentUser, onUpdateAdded }) => {
  const backendBaseUrl = import.meta.env.VITE_API_BASE_URL?.replace('/api', '') || 'http://localhost:8081';

  // Merge history status changes and progress updates
  const combinedEvents = [
    ...(history || []).map((h) => ({
      ...h,
      _eventType: 'STATUS_CHANGE',
      timestamp: new Date(h.createdAt || 0).getTime(),
    })),
    ...(updates || []).map((u) => ({
      ...u,
      _eventType: 'UPDATE',
      timestamp: new Date(u.createdAt || 0).getTime(),
    })),
  ].sort((a, b) => a.timestamp - b.timestamp);

  const canPostUpdates = currentUser && (currentUser.role === 'STAFF' || currentUser.role === 'ADMIN');

  return (
    <div className="complaint-timeline-wrapper">
      {/* Staff / Admin Update Posting Form */}
      {canPostUpdates && complaintId && (
        <AddUpdateForm complaintId={complaintId} onUpdateAdded={onUpdateAdded} />
      )}

      {combinedEvents.length === 0 ? (
        <p className="subtitle" style={{ fontSize: '0.85rem' }}>No history or progress updates recorded yet.</p>
      ) : (
        <div className="timeline">
          {combinedEvents.map((item, index) => {
            const isStatusChange = item._eventType === 'STATUS_CHANGE';

            if (isStatusChange) {
              return (
                <div key={`status-${item.id || index}`} className="timeline-item">
                  <div className="timeline-dot" style={{ background: 'var(--primary)' }}></div>
                  <div className="timeline-content">
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem', flexWrap: 'wrap', gap: '0.35rem' }}>
                      <div style={{ display: 'flex', alignItems: 'center', gap: '0.4rem', flexWrap: 'wrap' }}>
                        {item.previousStatus && <Badge text={item.previousStatus} />}
                        {item.previousStatus && <ArrowRight size={14} style={{ color: 'var(--text-muted)' }} />}
                        <Badge text={item.newStatus} />
                        <span
                          style={{
                            fontSize: '0.72rem',
                            padding: '0.15rem 0.45rem',
                            borderRadius: '4px',
                            background: 'rgba(99, 102, 241, 0.12)',
                            color: 'var(--primary)',
                            fontWeight: 600,
                          }}
                        >
                          Status Transition
                        </span>
                      </div>
                      <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)', display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
                        <Clock size={14} />
                        {new Date(item.createdAt).toLocaleString()}
                      </span>
                    </div>

                    <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', display: 'flex', alignItems: 'center', gap: '0.35rem', marginBottom: '0.35rem' }}>
                      <User size={14} />
                      <span>By <strong>{item.changedByUserName || 'System'}</strong></span>
                    </div>

                    {item.remarks && (
                      <div
                        style={{
                          fontSize: '0.9rem',
                          color: 'var(--text-main)',
                          display: 'flex',
                          alignItems: 'flex-start',
                          gap: '0.35rem',
                          background: 'rgba(255,255,255,0.03)',
                          padding: '0.5rem 0.75rem',
                          borderRadius: '4px',
                          marginTop: '0.5rem',
                        }}
                      >
                        <MessageSquare size={14} style={{ marginTop: '3px', color: 'var(--primary)', flexShrink: 0 }} />
                        <span>{item.remarks}</span>
                      </div>
                    )}
                  </div>
                </div>
              );
            }

            // Progress Update / Internal Note / Reopen Request Event
            const isInternal = Boolean(item.isInternal || item.updateType === 'INTERNAL_NOTE');
            const isReopen = item.updateType === 'REOPEN_REQUEST';

            return (
              <div key={`update-${item.id || index}`} className="timeline-item">
                <div
                  className="timeline-dot"
                  style={{
                    background: isInternal ? '#f59e0b' : isReopen ? '#f43f5e' : '#3b82f6',
                  }}
                ></div>

                <div
                  className="timeline-content"
                  style={{
                    background: isInternal ? 'rgba(245, 158, 11, 0.06)' : 'var(--bg-card)',
                    border: isInternal ? '1px solid rgba(245, 158, 11, 0.25)' : '1px solid var(--border-color)',
                  }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem', flexWrap: 'wrap', gap: '0.35rem' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
                      {isInternal ? (
                        <span
                          style={{
                            fontSize: '0.75rem',
                            padding: '0.2rem 0.5rem',
                            borderRadius: '4px',
                            background: 'rgba(245, 158, 11, 0.18)',
                            color: '#f59e0b',
                            fontWeight: 700,
                            display: 'inline-flex',
                            alignItems: 'center',
                            gap: '0.25rem',
                          }}
                        >
                          <Lock size={12} /> Internal Note
                        </span>
                      ) : isReopen ? (
                        <span
                          style={{
                            fontSize: '0.75rem',
                            padding: '0.2rem 0.5rem',
                            borderRadius: '4px',
                            background: 'rgba(244, 63, 94, 0.18)',
                            color: '#fb7185',
                            fontWeight: 700,
                            display: 'inline-flex',
                            alignItems: 'center',
                            gap: '0.25rem',
                          }}
                        >
                          <RotateCcw size={12} /> Reopen Request
                        </span>
                      ) : (
                        <span
                          style={{
                            fontSize: '0.75rem',
                            padding: '0.2rem 0.5rem',
                            borderRadius: '4px',
                            background: 'rgba(59, 130, 246, 0.15)',
                            color: '#60a5fa',
                            fontWeight: 700,
                            display: 'inline-flex',
                            alignItems: 'center',
                            gap: '0.25rem',
                          }}
                        >
                          <Eye size={12} /> Public Update
                        </span>
                      )}
                    </div>

                    <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)', display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
                      <Clock size={14} />
                      {new Date(item.createdAt).toLocaleString()}
                    </span>
                  </div>

                  <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', display: 'flex', alignItems: 'center', gap: '0.35rem', marginBottom: '0.5rem' }}>
                    <User size={14} />
                    <span>
                      By <strong>{item.userName}</strong> ({item.userRole})
                    </span>
                  </div>

                  <div
                    style={{
                      fontSize: '0.92rem',
                      color: 'var(--text-main)',
                      lineHeight: '1.5',
                      whiteSpace: 'pre-wrap',
                      marginBottom: item.attachments && item.attachments.length > 0 ? '0.75rem' : '0',
                    }}
                  >
                    {item.message}
                  </div>

                  {/* Attachments Section */}
                  {item.attachments && item.attachments.length > 0 && (
                    <div style={{ marginTop: '0.75rem', paddingTop: '0.5rem', borderTop: '1px solid rgba(255,255,255,0.06)' }}>
                      <div style={{ fontSize: '0.78rem', color: 'var(--text-muted)', fontWeight: 600, marginBottom: '0.35rem' }}>
                        Attachments ({item.attachments.length}):
                      </div>
                      <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem' }}>
                        {item.attachments.map((att) => {
                          const fullUrl = `${backendBaseUrl}${att.fileUrl}`;
                          return (
                            <a
                              key={att.id}
                              href={fullUrl}
                              target="_blank"
                              rel="noopener noreferrer"
                              style={{
                                display: 'inline-flex',
                                alignItems: 'center',
                                gap: '0.4rem',
                                fontSize: '0.8rem',
                                padding: '0.3rem 0.6rem',
                                borderRadius: 'var(--radius-sm)',
                                background: 'rgba(255, 255, 255, 0.05)',
                                border: '1px solid var(--border-color)',
                                color: 'var(--text-main)',
                                textDecoration: 'none',
                                transition: 'all 0.15s ease',
                              }}
                              onMouseOver={(e) => (e.currentTarget.style.borderColor = 'var(--primary)')}
                              onMouseOut={(e) => (e.currentTarget.style.borderColor = 'var(--border-color)')}
                            >
                              {getFileIcon(att.fileName)}
                              <span style={{ maxWidth: '180px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                                {att.fileName}
                              </span>
                              <span style={{ fontSize: '0.72rem', color: 'var(--text-muted)' }}>
                                {formatFileSize(att.fileSize)}
                              </span>
                            </a>
                          );
                        })}
                      </div>
                    </div>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
};

export default ComplaintTimeline;
