import React, { useState } from 'react';
import complaintService from '../../services/complaintService';
import { useNotification } from '../../context/NotificationContext';
import { Send, Lock, Eye, Paperclip, X, AlertCircle } from 'lucide-react';

const MAX_FILE_SIZE = 5 * 1024 * 1024; // 5 MB
const ALLOWED_EXTENSIONS = ['.jpg', '.jpeg', '.png', '.webp', '.pdf', '.doc', '.docx'];

const AddUpdateForm = ({ complaintId, onUpdateAdded }) => {
  const [updateType, setUpdateType] = useState('PUBLIC_UPDATE');
  const [message, setMessage] = useState('');
  const [files, setFiles] = useState([]);
  const [fileError, setFileError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const { addToast } = useNotification();

  const handleFileChange = (e) => {
    setFileError('');
    const selectedFiles = Array.from(e.target.files || []);
    if (selectedFiles.length === 0) return;

    const validFiles = [];
    for (const file of selectedFiles) {
      // Validate file size
      if (file.size > MAX_FILE_SIZE) {
        setFileError(`File "${file.name}" exceeds the maximum 5 MB size limit.`);
        return;
      }

      // Validate file extension
      const fileNameLower = file.name.toLowerCase();
      const isValidExt = ALLOWED_EXTENSIONS.some((ext) => fileNameLower.endsWith(ext));
      if (!isValidExt) {
        setFileError(
          `File "${file.name}" has an unsupported format. Allowed types: ${ALLOWED_EXTENSIONS.join(', ')}`
        );
        return;
      }

      validFiles.push(file);
    }

    setFiles((prev) => [...prev, ...validFiles]);
    e.target.value = null; // reset input
  };

  const removeFile = (indexToRemove) => {
    setFiles((prev) => prev.filter((_, idx) => idx !== indexToRemove));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!message.trim()) {
      addToast('Please enter an update message.', 'error');
      return;
    }

    if (message.trim().length < 3) {
      addToast('Message must be at least 3 characters long.', 'error');
      return;
    }

    setSubmitting(true);
    setFileError('');

    const isInternal = updateType === 'INTERNAL_NOTE';

    try {
      await complaintService.addStaffUpdate(complaintId, {
        message: message.trim(),
        updateType,
        isInternal,
        files,
      });

      addToast(
        isInternal ? 'Internal note added successfully' : 'Public update posted successfully',
        'success'
      );

      // Clear form
      setMessage('');
      setFiles([]);
      setUpdateType('PUBLIC_UPDATE');

      // Refresh timeline
      if (onUpdateAdded) {
        onUpdateAdded();
      }
    } catch (err) {
      console.error('Failed to post timeline update', err);
      const errorMsg = err.response?.data?.message || 'Failed to post complaint update';
      addToast(errorMsg, 'error');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div
      className="card"
      style={{
        background: updateType === 'INTERNAL_NOTE' ? 'rgba(245, 158, 11, 0.05)' : 'var(--bg-card)',
        border: updateType === 'INTERNAL_NOTE' ? '1px solid rgba(245, 158, 11, 0.3)' : '1px solid var(--border-color)',
        transition: 'all 0.2s ease',
        marginBottom: '1.5rem',
      }}
    >
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem', flexWrap: 'wrap', gap: '0.5rem' }}>
        <h4 style={{ margin: 0, fontSize: '1rem', display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
          {updateType === 'INTERNAL_NOTE' ? <Lock size={16} style={{ color: '#f59e0b' }} /> : <Eye size={16} style={{ color: 'var(--primary)' }} />}
          <span>{updateType === 'INTERNAL_NOTE' ? 'Add Internal Note (Staff Only)' : 'Post Public Update'}</span>
        </h4>

        {/* Update Type Selector Pills */}
        <div style={{ display: 'flex', gap: '0.35rem', background: 'var(--bg-input)', padding: '0.2rem', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border-color)' }}>
          <button
            type="button"
            className="btn btn-sm"
            style={{
              padding: '0.25rem 0.6rem',
              fontSize: '0.75rem',
              borderRadius: 'var(--radius-sm)',
              background: updateType === 'PUBLIC_UPDATE' ? 'var(--primary)' : 'transparent',
              color: updateType === 'PUBLIC_UPDATE' ? '#ffffff' : 'var(--text-muted)',
              border: 'none',
              cursor: 'pointer',
              fontWeight: 600,
            }}
            onClick={() => setUpdateType('PUBLIC_UPDATE')}
          >
            📢 Public Update
          </button>
          <button
            type="button"
            className="btn btn-sm"
            style={{
              padding: '0.25rem 0.6rem',
              fontSize: '0.75rem',
              borderRadius: 'var(--radius-sm)',
              background: updateType === 'INTERNAL_NOTE' ? '#d97706' : 'transparent',
              color: updateType === 'INTERNAL_NOTE' ? '#ffffff' : 'var(--text-muted)',
              border: 'none',
              cursor: 'pointer',
              fontWeight: 600,
            }}
            onClick={() => setUpdateType('INTERNAL_NOTE')}
          >
            🔒 Internal Note
          </button>
        </div>
      </div>

      <form onSubmit={handleSubmit}>
        <div className="form-group" style={{ marginBottom: '0.75rem' }}>
          <textarea
            className="form-control"
            rows={3}
            placeholder={
              updateType === 'INTERNAL_NOTE'
                ? 'Type internal note for department staff and admins...'
                : 'Type progress update visible to the student...'
            }
            value={message}
            onChange={(e) => setMessage(e.target.value)}
            disabled={submitting}
            required
          ></textarea>
        </div>

        {fileError && (
          <div
            style={{
              fontSize: '0.8rem',
              color: '#f87171',
              display: 'flex',
              alignItems: 'center',
              gap: '0.35rem',
              marginBottom: '0.75rem',
              background: 'rgba(239, 68, 68, 0.1)',
              padding: '0.4rem 0.6rem',
              borderRadius: 'var(--radius-sm)',
            }}
          >
            <AlertCircle size={14} />
            <span>{fileError}</span>
          </div>
        )}

        {/* Selected File Chips */}
        {files.length > 0 && (
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem', marginBottom: '0.75rem' }}>
            {files.map((file, index) => (
              <div
                key={index}
                style={{
                  display: 'inline-flex',
                  alignItems: 'center',
                  gap: '0.35rem',
                  fontSize: '0.75rem',
                  background: 'rgba(99, 102, 241, 0.12)',
                  border: '1px solid rgba(99, 102, 241, 0.25)',
                  color: 'var(--text-main)',
                  padding: '0.25rem 0.5rem',
                  borderRadius: '12px',
                }}
              >
                <Paperclip size={12} style={{ color: 'var(--primary)' }} />
                <span style={{ maxWidth: '160px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                  {file.name}
                </span>
                <span style={{ fontSize: '0.7rem', color: 'var(--text-muted)' }}>
                  ({(file.size / 1024).toFixed(0)} KB)
                </span>
                <X
                  size={14}
                  style={{ cursor: 'pointer', color: '#f87171', marginLeft: '0.2rem' }}
                  onClick={() => removeFile(index)}
                />
              </div>
            ))}
          </div>
        )}

        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div>
            <label
              htmlFor="timeline-file-input"
              className="btn btn-secondary btn-sm"
              style={{
                display: 'inline-flex',
                alignItems: 'center',
                gap: '0.35rem',
                cursor: 'pointer',
                fontSize: '0.78rem',
              }}
            >
              <Paperclip size={14} />
              <span>Attach Files ({files.length})</span>
            </label>
            <input
              id="timeline-file-input"
              type="file"
              multiple
              style={{ display: 'none' }}
              onChange={handleFileChange}
              accept=".jpg,.jpeg,.png,.webp,.pdf,.doc,.docx"
              disabled={submitting}
            />
          </div>

          <button
            type="submit"
            className="btn btn-primary btn-sm"
            disabled={submitting || !message.trim()}
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: '0.4rem',
              background: updateType === 'INTERNAL_NOTE' ? '#d97706' : 'var(--primary)',
            }}
          >
            <Send size={14} />
            <span>{submitting ? 'Posting...' : updateType === 'INTERNAL_NOTE' ? 'Post Internal Note' : 'Post Public Update'}</span>
          </button>
        </div>
      </form>
    </div>
  );
};

export default AddUpdateForm;
