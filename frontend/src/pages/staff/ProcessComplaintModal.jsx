import React, { useState, useEffect } from 'react';
import complaintService from '../../services/complaintService';
import facultyService from '../../services/facultyService';
import { useNotification } from '../../context/NotificationContext';
import { UserCheck, CheckCircle2 } from 'lucide-react';

const ProcessComplaintModal = ({ complaint, onClose, onSuccess, initialTab = 'status' }) => {
  const [activeTab, setActiveTab] = useState(initialTab);
  const [status, setStatus] = useState(complaint.status === 'ASSIGNED' ? 'IN_PROGRESS' : 'RESOLVED');
  const [resolutionRemarks, setResolutionRemarks] = useState('');
  
  // Faculty assignment states
  const [facultyList, setFacultyList] = useState([]);
  const [loadingFaculty, setLoadingFaculty] = useState(false);
  const [selectedFacultyId, setSelectedFacultyId] = useState(
    complaint.facultyId ? String(complaint.facultyId) : ''
  );
  const [facultyRemarks, setFacultyRemarks] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const { addToast } = useNotification();

  useEffect(() => {
    if (activeTab === 'faculty') {
      const targetDeptId = complaint?.departmentId || complaint?.department?.id;

      if (!targetDeptId) {
        setFacultyList([]);
        return;
      }

      const fetchFaculty = async () => {
        setLoadingFaculty(true);
        try {
          const res = await facultyService.getActiveFaculty({ departmentId: targetDeptId });
          let list = res.data || [];

          // When assigning a complaint relevant to Other Staff (category 'OTHER' or department 'Other / General Support' / 'General Administration'),
          // include active Other Staff in the eligible assignee list
          const catName = (complaint?.categoryName || complaint?.category?.name || '').toUpperCase();
          const deptName = complaint?.departmentName || complaint?.department?.name || '';
          const isOtherRelevant = catName === 'OTHER' || 
                                  deptName.includes('Other / General Support') || 
                                  deptName.includes('General Administration');

          if (isOtherRelevant) {
            try {
              const otherRes = await facultyService.getActiveFaculty({ category: 'Other Staff' });
              const otherList = otherRes.data || [];
              const existingIds = new Set(list.map(f => f.id));
              for (const os of otherList) {
                if (!existingIds.has(os.id)) {
                  list.push(os);
                  existingIds.add(os.id);
                }
              }
            } catch (err) {
              console.warn('Failed to fetch additional other staff assignees', err);
            }
          }

          setFacultyList(list);
        } catch (err) {
          console.error('Failed to load faculty directory list', err);
          addToast('Failed to load active staff directory', 'error');
        } finally {
          setLoadingFaculty(false);
        }
      };
      fetchFaculty();
    }
  }, [activeTab, complaint?.departmentId, complaint?.department?.id, complaint?.categoryName, complaint?.category?.name, complaint?.departmentName, complaint?.department?.name, addToast]);

  const handleStatusSubmit = async (e) => {
    e.preventDefault();
    if (status === 'RESOLVED' && !resolutionRemarks.trim()) {
      addToast('Please provide resolution remarks when resolving a complaint', 'error');
      return;
    }

    setSubmitting(true);
    try {
      const res = await complaintService.updateComplaintStatus(
        complaint.id,
        status,
        resolutionRemarks
      );

      addToast(`Ticket ${complaint.ticketNumber} status updated to ${status}!`, 'success');
      onSuccess(res.data);
      onClose();
    } catch (err) {
      const errorMsg = err.response?.data?.message || 'Failed to update complaint status';
      addToast(errorMsg, 'error');
    } finally {
      setSubmitting(false);
    }
  };

  const handleFacultySubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      const res = await complaintService.assignFaculty(
        complaint.id,
        selectedFacultyId ? Number(selectedFacultyId) : null,
        facultyRemarks.trim()
      );

      addToast(`Faculty assignment updated for ticket ${complaint.ticketNumber}!`, 'success');
      onSuccess(res.data);
      onClose();
    } catch (err) {
      const errorMsg = err.response?.data?.message || 'Failed to update faculty assignment';
      addToast(errorMsg, 'error');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="modal-overlay">
      <div className="modal-content" style={{ maxWidth: '520px' }}>
        <h2>Manage Complaint Ticket</h2>
        <p className="subtitle">Ticket: <strong>{complaint.ticketNumber}</strong> ({complaint.title})</p>

        {/* Action Tabs */}
        <div style={{
          display: 'flex',
          gap: '0.5rem',
          marginBottom: '1.25rem',
          borderBottom: '1px solid var(--border-color)',
          paddingBottom: '0.75rem'
        }}>
          <button
            type="button"
            className={`btn btn-sm ${activeTab === 'status' ? 'btn-primary' : 'btn-secondary'}`}
            onClick={() => setActiveTab('status')}
            style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}
          >
            <CheckCircle2 size={15} />
            <span>Process Status</span>
          </button>
          <button
            type="button"
            className={`btn btn-sm ${activeTab === 'faculty' ? 'btn-primary' : 'btn-secondary'}`}
            onClick={() => setActiveTab('faculty')}
            style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}
          >
            <UserCheck size={15} />
            <span>Assign / Reassign Staff</span>
          </button>
        </div>

        {/* Tab 1: Status Processing */}
        {activeTab === 'status' && (
          <form onSubmit={handleStatusSubmit}>
            <div className="form-group">
              <label className="form-label">New Status *</label>
              <select
                className="form-control"
                value={status}
                onChange={(e) => setStatus(e.target.value)}
                required
              >
                {complaint.status === 'ASSIGNED' && (
                  <option value="IN_PROGRESS">IN_PROGRESS (Mark Under Inspection)</option>
                )}
                <option value="RESOLVED">RESOLVED (Complete Issue Resolution)</option>
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">
                Resolution Remarks / Action Details {status === 'RESOLVED' ? '*' : '(Optional)'}
              </label>
              <textarea
                className="form-control"
                placeholder="Describe the action taken by the department staff..."
                value={resolutionRemarks}
                onChange={(e) => setResolutionRemarks(e.target.value)}
                required={status === 'RESOLVED'}
                rows={3}
              ></textarea>
            </div>

            <div style={{ display: 'flex', gap: '0.75rem', justifyContent: 'flex-end', marginTop: '1.5rem' }}>
              <button type="button" className="btn btn-secondary" onClick={onClose}>
                Cancel
              </button>
              <button type="submit" className="btn btn-primary" disabled={submitting}>
                {submitting ? 'Updating...' : 'Update Status'}
              </button>
            </div>
          </form>
        )}

        {/* Tab 2: Faculty Assignment */}
        {activeTab === 'faculty' && (
          <form onSubmit={handleFacultySubmit}>
            <div className="form-group">
              <label className="form-label">Currently Assigned Staff Member</label>
              <div style={{ fontSize: '0.9rem', marginBottom: '0.75rem', color: complaint.facultyName ? 'var(--primary)' : 'var(--text-muted)', fontWeight: 600 }}>
                {complaint.facultyName ? (
                  <span>👤 {complaint.facultyName} ({complaint.facultyCode || complaint.facultyDesignation})</span>
                ) : (
                  <span>No faculty/staff member currently assigned</span>
                )}
              </div>
            </div>

            <div className="form-group">
              <label className="form-label">Select Staff / Faculty Member</label>
              {loadingFaculty ? (
                <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', padding: '0.5rem 0' }}>
                  Loading active department personnel...
                </div>
              ) : (
                <select
                  className="form-control"
                  value={selectedFacultyId}
                  onChange={(e) => setSelectedFacultyId(e.target.value)}
                >
                  <option value="">-- Unassign / No Specific Staff Member --</option>
                  {facultyList.map((fac) => (
                    <option key={fac.id} value={fac.id}>
                      {fac.fullName} ({fac.facultyId ? fac.facultyId + ' - ' : ''}{fac.designation}{fac.departmentName ? `, ${fac.departmentName}` : ''})
                    </option>
                  ))}
                </select>
              )}
            </div>

            <div className="form-group">
              <label className="form-label">Assignment Remarks (Optional)</label>
              <input
                type="text"
                className="form-control"
                placeholder="e.g. Assigned for on-site inspection / Course instructor requested"
                value={facultyRemarks}
                onChange={(e) => setFacultyRemarks(e.target.value)}
              />
            </div>

            <div style={{ display: 'flex', gap: '0.75rem', justifyContent: 'flex-end', marginTop: '1.5rem' }}>
              <button type="button" className="btn btn-secondary" onClick={onClose}>
                Cancel
              </button>
              <button type="submit" className="btn btn-primary" disabled={submitting}>
                {submitting ? 'Saving...' : 'Save Faculty Assignment'}
              </button>
            </div>
          </form>
        )}
      </div>
    </div>
  );
};

export default ProcessComplaintModal;
