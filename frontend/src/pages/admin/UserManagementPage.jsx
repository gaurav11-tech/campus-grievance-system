import React, { useState, useEffect } from 'react';
import adminService from '../../services/adminService';
import StatusBadge from '../../components/common/StatusBadge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import ErrorMessage from '../../components/common/ErrorMessage';
import { useNotification } from '../../context/NotificationContext';
import { Search, Edit2, UserCheck, UserX, X, AlertTriangle } from 'lucide-react';

const UserManagementPage = () => {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [roleFilter, setRoleFilter] = useState('ALL');

  const { addToast } = useNotification();

  // Edit Modal State
  const [showEditModal, setShowEditModal] = useState(false);
  const [selectedStudent, setSelectedStudent] = useState(null);
  const [editFullName, setEditFullName] = useState('');
  const [editEmail, setEditEmail] = useState('');
  const [editStudentId, setEditStudentId] = useState('');
  const [savingEdit, setSavingEdit] = useState(false);

  // Status Confirmation Modal State
  const [showStatusModal, setShowStatusModal] = useState(false);
  const [statusTargetStudent, setStatusTargetStudent] = useState(null);
  const [targetNewStatus, setTargetNewStatus] = useState(true);
  const [statusLoading, setStatusLoading] = useState(false);

  const fetchUsers = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await adminService.getAllUsers();
      setUsers(res.data || []);
    } catch (err) {
      console.error('Failed to load users', err);
      setError(err.response?.data?.message || 'Failed to load user directory');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchUsers();
  }, []);

  const filtered = users.filter((u) => {
    const matchesSearch =
      u.fullName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      u.email?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      (u.studentId && u.studentId.toLowerCase().includes(searchTerm.toLowerCase()));

    const matchesRole = roleFilter === 'ALL' || u.role === roleFilter;
    return matchesSearch && matchesRole;
  });

  // Open Edit Modal for a Student
  const handleOpenEdit = (student) => {
    setSelectedStudent(student);
    setEditFullName(student.fullName || '');
    setEditEmail(student.email || '');
    setEditStudentId(student.studentId || '');
    setShowEditModal(true);
  };

  // Submit Student Profile Edit
  const handleSaveEdit = async (e) => {
    e.preventDefault();
    if (!selectedStudent) return;

    const trimmedName = editFullName.trim();
    const trimmedEmail = editEmail.trim();
    const trimmedId = editStudentId.trim();

    if (!trimmedName) {
      addToast('Full name is required', 'error');
      return;
    }

    if (!trimmedEmail) {
      addToast('Email address is required', 'error');
      return;
    }

    setSavingEdit(true);
    try {
      const res = await adminService.updateStudentProfile(selectedStudent.id, {
        fullName: trimmedName,
        email: trimmedEmail,
        studentId: trimmedId || null
      });

      addToast(res.message || 'Student profile updated successfully', 'success');
      setShowEditModal(false);
      setSelectedStudent(null);
      await fetchUsers();
    } catch (err) {
      console.error('Failed to update student profile', err);
      const msg = err.response?.data?.message || 'Failed to update student profile';
      addToast(msg, 'error');
    } finally {
      setSavingEdit(false);
    }
  };

  // Open Status Confirmation Modal
  const handlePromptStatusChange = (student, newStatus) => {
    setStatusTargetStudent(student);
    setTargetNewStatus(newStatus);
    setShowStatusModal(true);
  };

  // Confirm Status Change
  const handleConfirmStatusChange = async () => {
    if (!statusTargetStudent) return;

    setStatusLoading(true);
    try {
      const res = await adminService.toggleUserStatus(statusTargetStudent.id, targetNewStatus);
      addToast(res.message || `Student account ${targetNewStatus ? 'activated' : 'deactivated'} successfully`, 'success');
      setShowStatusModal(false);
      setStatusTargetStudent(null);
      await fetchUsers();
    } catch (err) {
      console.error('Failed to change student account status', err);
      const msg = err.response?.data?.message || 'Failed to update account status';
      addToast(msg, 'error');
    } finally {
      setStatusLoading(false);
    }
  };

  if (loading) {
    return <LoadingSpinner message="Loading user directory..." />;
  }

  return (
    <div className="page-container">
      <div style={{ marginBottom: '1.5rem' }}>
        <h1>User Directory Management</h1>
        <p className="subtitle">Registered institution users: Students, Department Staff, and System Admins</p>
      </div>

      {error && <ErrorMessage message={error} onRetry={fetchUsers} />}

      <div className="filter-bar card" style={{ padding: '1rem 1.25rem', marginBottom: '1.5rem' }}>
        <div className="search-box">
          <Search size={18} className="search-icon" />
          <input
            type="text"
            className="form-control"
            placeholder="Search by name, email, roll number..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
        </div>

        <select
          className="form-control"
          value={roleFilter}
          onChange={(e) => setRoleFilter(e.target.value)}
          style={{ width: '160px' }}
        >
          <option value="ALL">All Roles</option>
          <option value="STUDENT">STUDENT</option>
          <option value="STAFF">STAFF</option>
          <option value="ADMIN">ADMIN</option>
        </select>
      </div>

      <div className="card">
        <div className="table-container">
          <table className="table">
            <thead>
              <tr>
                <th>User ID</th>
                <th>Full Name</th>
                <th>Email Address</th>
                <th>Role</th>
                <th>Student ID / Department</th>
                <th>Status</th>
                <th>Registered Date</th>
                <th style={{ textAlign: 'right' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {filtered.length === 0 ? (
                <tr>
                  <td colSpan={8} style={{ textAlign: 'center', padding: '2rem', color: 'var(--text-muted)' }}>
                    No users found matching your search criteria.
                  </td>
                </tr>
              ) : (
                filtered.map((u) => (
                  <tr key={u.id}>
                    <td style={{ fontWeight: 700 }}>#{u.id}</td>
                    <td style={{ fontWeight: 600 }}>{u.fullName}</td>
                    <td>{u.email}</td>
                    <td><StatusBadge status={u.role} /></td>
                    <td>
                      {u.role === 'STUDENT'
                        ? u.studentId || 'N/A'
                        : u.departmentName || 'General Admin'}
                    </td>
                    <td>
                      <StatusBadge status={u.isActive ? 'ACTIVE' : 'INACTIVE'} />
                    </td>
                    <td>{new Date(u.createdAt).toLocaleDateString()}</td>
                    <td style={{ textAlign: 'right' }}>
                      {u.role === 'STUDENT' ? (
                        <div style={{ display: 'inline-flex', gap: '0.4rem', justifyContent: 'flex-end' }}>
                          <button
                            onClick={() => handleOpenEdit(u)}
                            className="btn btn-secondary btn-sm"
                            title="Edit Student Profile"
                            style={{ padding: '0.35rem 0.65rem', display: 'inline-flex', alignItems: 'center', gap: '0.3rem' }}
                          >
                            <Edit2 size={13} />
                            <span>Edit</span>
                          </button>

                          {u.isActive ? (
                            <button
                              onClick={() => handlePromptStatusChange(u, false)}
                              className="btn btn-secondary btn-sm"
                              title="Deactivate Student Account"
                              style={{
                                padding: '0.35rem 0.65rem',
                                display: 'inline-flex',
                                alignItems: 'center',
                                gap: '0.3rem',
                                color: '#ef4444',
                                borderColor: 'rgba(239, 68, 68, 0.4)'
                              }}
                            >
                              <UserX size={13} />
                              <span>Deactivate</span>
                            </button>
                          ) : (
                            <button
                              onClick={() => handlePromptStatusChange(u, true)}
                              className="btn btn-secondary btn-sm"
                              title="Activate Student Account"
                              style={{
                                padding: '0.35rem 0.65rem',
                                display: 'inline-flex',
                                alignItems: 'center',
                                gap: '0.3rem',
                                color: '#10b981',
                                borderColor: 'rgba(16, 185, 129, 0.4)'
                              }}
                            >
                              <UserCheck size={13} />
                              <span>Activate</span>
                            </button>
                          )}
                        </div>
                      ) : (
                        <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                          {u.role === 'STAFF' ? 'Staff Directory' : 'System Admin'}
                        </span>
                      )}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* EDIT STUDENT PROFILE MODAL */}
      {showEditModal && selectedStudent && (
        <div className="modal-overlay">
          <div className="modal-content" style={{ maxWidth: '520px', width: '100%' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
              <h2 style={{ fontSize: '1.25rem', margin: 0 }}>Edit Student Profile</h2>
              <button
                type="button"
                onClick={() => {
                  if (!savingEdit) {
                    setShowEditModal(false);
                    setSelectedStudent(null);
                  }
                }}
                disabled={savingEdit}
                style={{ background: 'none', border: 'none', color: 'var(--text-muted)', cursor: 'pointer' }}
              >
                <X size={20} />
              </button>
            </div>
            <p className="subtitle" style={{ fontSize: '0.85rem', marginBottom: '1.25rem' }}>
              Update registration details for student <strong>#{selectedStudent.id}</strong>. Passwords and historical complaints remain unchanged.
            </p>

            <form onSubmit={handleSaveEdit}>
              <div className="form-group">
                <label className="form-label">Full Name *</label>
                <input
                  type="text"
                  className="form-control"
                  placeholder="e.g. Alex Johnson"
                  value={editFullName}
                  onChange={(e) => setEditFullName(e.target.value)}
                  disabled={savingEdit}
                  required
                />
              </div>

              <div className="form-group">
                <label className="form-label">Campus Email Address *</label>
                <input
                  type="email"
                  className="form-control"
                  placeholder="e.g. student@campus.edu"
                  value={editEmail}
                  onChange={(e) => setEditEmail(e.target.value)}
                  disabled={savingEdit}
                  required
                />
                <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', display: 'block', marginTop: '0.25rem' }}>
                  Must be unique across all system users. The student can retain their current email.
                </span>
              </div>

              <div className="form-group">
                <label className="form-label">Student Roll Number / ID</label>
                <input
                  type="text"
                  className="form-control"
                  placeholder="e.g. STU-2026-001"
                  value={editStudentId}
                  onChange={(e) => setEditStudentId(e.target.value)}
                  disabled={savingEdit}
                />
              </div>

              <div style={{
                display: 'flex',
                justifyContent: 'flex-end',
                gap: '0.75rem',
                marginTop: '1.5rem',
                paddingTop: '1rem',
                borderTop: '1px solid var(--border-color)'
              }}>
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => {
                    setShowEditModal(false);
                    setSelectedStudent(null);
                  }}
                  disabled={savingEdit}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={savingEdit}
                >
                  {savingEdit ? 'Saving Changes...' : 'Save Changes'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* ACTIVATE / DEACTIVATE CONFIRMATION MODAL */}
      {showStatusModal && statusTargetStudent && (
        <div className="modal-overlay">
          <div className="modal-content" style={{ maxWidth: '460px', width: '100%' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginBottom: '1rem' }}>
              <div style={{
                width: '42px',
                height: '42px',
                borderRadius: '50%',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                backgroundColor: targetNewStatus ? 'rgba(16, 185, 129, 0.15)' : 'rgba(239, 68, 68, 0.15)',
                color: targetNewStatus ? '#10b981' : '#ef4444'
              }}>
                <AlertTriangle size={22} />
              </div>
              <div>
                <h3 style={{ margin: 0, fontSize: '1.15rem' }}>
                  {targetNewStatus ? 'Activate Student Account' : 'Deactivate Student Account'}
                </h3>
                <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                  User #{statusTargetStudent.id} • {statusTargetStudent.fullName}
                </span>
              </div>
            </div>

            <p style={{ fontSize: '0.88rem', color: 'var(--text-main)', lineHeight: 1.5, marginBottom: '1.25rem' }}>
              {targetNewStatus ? (
                <>
                  Are you sure you want to <strong>activate</strong> this student account? The student will be allowed to log in and submit grievances again.
                </>
              ) : (
                <>
                  Are you sure you want to <strong>deactivate</strong> this student account? The student will be immediately blocked from logging in and accessing student features.
                  <br /><br />
                  <span style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
                    * All existing complaints, history, updates, and feedback will remain completely preserved and accessible to administrators and staff.
                  </span>
                </>
              )}
            </p>

            <div style={{
              display: 'flex',
              justifyContent: 'flex-end',
              gap: '0.75rem',
              paddingTop: '1rem',
              borderTop: '1px solid var(--border-color)'
            }}>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => {
                  setShowStatusModal(false);
                  setStatusTargetStudent(null);
                }}
                disabled={statusLoading}
              >
                Cancel
              </button>
              <button
                type="button"
                className={targetNewStatus ? 'btn btn-primary' : 'btn btn-danger'}
                style={!targetNewStatus ? { backgroundColor: '#dc2626', borderColor: '#dc2626', color: '#fff' } : {}}
                onClick={handleConfirmStatusChange}
                disabled={statusLoading}
              >
                {statusLoading
                  ? (targetNewStatus ? 'Activating...' : 'Deactivating...')
                  : (targetNewStatus ? 'Confirm Activation' : 'Confirm Deactivation')}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default UserManagementPage;
