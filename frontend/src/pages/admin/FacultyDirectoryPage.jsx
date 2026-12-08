import React, { useState, useEffect } from 'react';
import facultyService from '../../services/facultyService';
import adminService from '../../services/adminService';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import ErrorMessage from '../../components/common/ErrorMessage';
import { useNotification } from '../../context/NotificationContext';
import { 
  Plus, 
  Search, 
  Edit2, 
  UserCheck, 
  UserX, 
  Building2, 
  Mail, 
  Phone, 
  Award, 
  Users, 
  CheckCircle2, 
  XCircle,
  GraduationCap,
  Home,
  Utensils,
  Wrench,
  ShieldCheck,
  X,
  AlertTriangle,
  ChevronDown
} from 'lucide-react';

const SUGGESTED_OTHER_DESIGNATIONS = [
  'Security Guard',
  'Driver',
  'Electrician',
  'Plumber',
  'Housekeeping Staff',
  'Gardener',
  'Technician',
  'Office Assistant'
];

const STAFF_CATEGORIES = [
  { id: 'Academic / Faculty', label: 'Academic / Faculty', icon: GraduationCap, color: '#818cf8', bg: 'rgba(99, 102, 241, 0.15)' },
  { id: 'Hostel Staff', label: 'Hostel Staff', icon: Home, color: '#fbbf24', bg: 'rgba(245, 158, 11, 0.15)' },
  { id: 'Mess Staff', label: 'Mess Staff', icon: Utensils, color: '#34d399', bg: 'rgba(16, 185, 129, 0.15)' },
  { id: 'Infrastructure Staff', label: 'Infrastructure Staff', icon: Wrench, color: '#38bdf8', bg: 'rgba(6, 182, 212, 0.15)' },
  { id: 'General Administration', label: 'General Administration', icon: ShieldCheck, color: '#c084fc', bg: 'rgba(168, 85, 247, 0.15)' },
  { id: 'Other Staff', label: 'Other Staff', icon: Users, color: '#f472b6', bg: 'rgba(244, 114, 182, 0.15)' },
];

const FacultyDirectoryPage = () => {
  const [facultyList, setFacultyList] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // Filters
  const [searchTerm, setSearchTerm] = useState('');
  const [categoryFilter, setCategoryFilter] = useState('ALL');
  const [departmentFilter, setDepartmentFilter] = useState('ALL');
  const [statusFilter, setStatusFilter] = useState('ALL');

  // Modal State
  const [showModal, setShowModal] = useState(false);
  const [isEditing, setIsEditing] = useState(false);
  const [editId, setEditId] = useState(null);

  // Status Confirmation Modal State
  const [showStatusModal, setShowStatusModal] = useState(false);
  const [statusTargetFaculty, setStatusTargetFaculty] = useState(null);
  const [targetNewStatus, setTargetNewStatus] = useState(true);
  const [statusLoading, setStatusLoading] = useState(false);

  // Preview ID State
  const [previewLoading, setPreviewLoading] = useState(false);
  const [previewError, setPreviewError] = useState(null);
  const [isIdManuallyEdited, setIsIdManuallyEdited] = useState(false);

  // Dynamic Form Fields State
  const [category, setCategory] = useState('Academic / Faculty');
  const [facultyId, setFacultyId] = useState('');
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [departmentId, setDepartmentId] = useState('');
  const [designation, setDesignation] = useState('');
  const [assignedArea, setAssignedArea] = useState('');
  const [specialization, setSpecialization] = useState('');
  const [shift, setShift] = useState('');
  const [workType, setWorkType] = useState('');
  const [officeSection, setOfficeSection] = useState('');
  const [additionalNotes, setAdditionalNotes] = useState('');
  const [isActive, setIsActive] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  // Other Staff designation suggestions state
  const [showSuggestions, setShowSuggestions] = useState(false);
  const suggestionsRef = React.useRef(null);

  const { addToast } = useNotification();

  // Close designation suggestions dropdown on outside click
  useEffect(() => {
    const handleClickOutside = (e) => {
      if (suggestionsRef.current && !suggestionsRef.current.contains(e.target)) {
        setShowSuggestions(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  // Compute dynamic suggestions: predefined list + any custom designations in directory
  const allOtherStaffDesignations = React.useMemo(() => {
    const set = new Set(SUGGESTED_OTHER_DESIGNATIONS);
    facultyList
      .filter(f => f.category === 'Other Staff' && f.designation?.trim())
      .forEach(f => set.add(f.designation.trim()));
    return Array.from(set);
  }, [facultyList]);

  const filteredSuggestions = React.useMemo(() => {
    if (!designation.trim()) return allOtherStaffDesignations;
    const q = designation.toLowerCase().trim();
    return allOtherStaffDesignations.filter(d => d.toLowerCase().includes(q));
  }, [allOtherStaffDesignations, designation]);

  // Department options: Only Other Staff can select 'Other / General Support'
  const availableFormDepartments = React.useMemo(() => {
    if (category === 'Other Staff') {
      return departments;
    }
    return departments.filter(d => d.name !== 'Other / General Support');
  }, [departments, category]);

  const fetchInitialData = async () => {
    setLoading(true);
    setError(null);
    try {
      const [facRes, deptRes] = await Promise.all([
        facultyService.getAllFaculty(),
        adminService.getDepartments()
      ]);
      setFacultyList(facRes.data || []);
      setDepartments(deptRes.data || []);
    } catch (err) {
      console.error('Failed to load faculty directory data', err);
      setError(err.response?.data?.message || 'Failed to load faculty & staff records');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchInitialData();
  }, []);

  const fetchNextId = async (cat, deptId) => {
    if (isEditing) return;
    if (!cat || !deptId) {
      setFacultyId('');
      setIsIdManuallyEdited(false);
      return;
    }
    setPreviewLoading(true);
    setPreviewError(null);
    try {
      const res = await facultyService.getNextFacultyId(cat, deptId);
      if (res?.data?.facultyId) {
        setFacultyId(res.data.facultyId);
        setIsIdManuallyEdited(false);
      }
    } catch (err) {
      console.error('Failed to fetch next faculty ID preview:', err);
      setPreviewError(err.response?.data?.message || 'Failed to generate ID preview');
    } finally {
      setPreviewLoading(false);
    }
  };

  const openAddModal = () => {
    setIsEditing(false);
    setEditId(null);
    setIsIdManuallyEdited(false);
    setShowSuggestions(false);
    const initialCat = 'Academic / Faculty';
    const nonOtherDepts = departments.filter(d => d.name !== 'Other / General Support');
    const initialDeptId = nonOtherDepts.length > 0 ? nonOtherDepts[0].id : (departments.length > 0 ? departments[0].id : '');
    setCategory(initialCat);
    setFacultyId('');
    setFullName('');
    setEmail('');
    setPhone('');
    setDepartmentId(initialDeptId);
    setDesignation('Assistant Professor');
    setAssignedArea('');
    setSpecialization('');
    setShift('');
    setWorkType('');
    setOfficeSection('');
    setAdditionalNotes('');
    setIsActive(true);
    setShowModal(true);

    fetchNextId(initialCat, initialDeptId);
  };

  const openEditModal = (fac) => {
    setIsEditing(true);
    setEditId(fac.id);
    setShowSuggestions(false);
    const facCat = fac.category || 'Academic / Faculty';
    setCategory(facCat);
    setFacultyId(fac.facultyId || '');
    setFullName(fac.fullName || '');
    setEmail(fac.email || '');
    setPhone(fac.phone || '');
    setDepartmentId(fac.departmentId || (departments.length > 0 ? departments[0].id : ''));
    setDesignation(fac.designation || '');
    setAssignedArea(fac.assignedArea || '');
    setSpecialization(fac.specialization || '');
    setShift(fac.shift || '');
    setWorkType(fac.workType || '');
    setOfficeSection(fac.officeSection || '');
    setAdditionalNotes(fac.additionalNotes || '');
    setIsActive(fac.isActive ?? true);
    setShowModal(true);
  };

  // Helper when changing category in the Add/Edit form
  const handleCategoryChange = (newCat) => {
    setCategory(newCat);
    setSpecialization('');
    setAssignedArea('');
    setShift('');
    setWorkType('');
    setOfficeSection('');
    setAdditionalNotes('');
    setShowSuggestions(false);

    if (newCat === 'Academic / Faculty') setDesignation('Assistant Professor');
    else if (newCat === 'Hostel Staff') setDesignation('Warden');
    else if (newCat === 'Mess Staff') setDesignation('Mess Manager');
    else if (newCat === 'Infrastructure Staff') setDesignation('Maintenance Staff');
    else if (newCat === 'General Administration') setDesignation('Administrative Officer');
    else setDesignation('Security Guard');

    // Adjust department if switching away from Other Staff while Other / General Support was selected
    let nextDeptId = departmentId;
    if (newCat !== 'Other Staff') {
      const otherSupportDept = departments.find(d => d.name === 'Other / General Support');
      if (otherSupportDept && String(departmentId) === String(otherSupportDept.id)) {
        const nonOtherDepts = departments.filter(d => d.name !== 'Other / General Support');
        nextDeptId = nonOtherDepts.length > 0 ? nonOtherDepts[0].id : '';
        setDepartmentId(nextDeptId);
      }
    }

    if (!isEditing && nextDeptId) {
      fetchNextId(newCat, nextDeptId);
    }
  };

  const handleDepartmentChange = (newDeptId) => {
    setDepartmentId(newDeptId);
    if (!isEditing && category) {
      fetchNextId(category, newDeptId);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!fullName.trim() || !email.trim() || !designation.trim() || !departmentId || !category) {
      addToast('Please fill in all required fields (*)', 'error');
      return;
    }

    if (!isEditing && (!facultyId || previewLoading)) {
      addToast('Please wait for system-generated Staff ID to load before submitting.', 'error');
      return;
    }

    if (isEditing && !facultyId.trim()) {
      addToast('Staff / Faculty ID is required for editing', 'error');
      return;
    }

    setSubmitting(true);
    const payload = {
      facultyId: facultyId.trim(),
      fullName: fullName.trim(),
      email: email.trim(),
      category: category.trim(),
      phone: phone.trim() ? phone.trim() : null,
      departmentId: Number(departmentId),
      designation: designation.trim(),
      assignedArea: assignedArea.trim() ? assignedArea.trim() : null,
      specialization: specialization.trim() ? specialization.trim() : null,
      shift: shift.trim() ? shift.trim() : null,
      workType: workType.trim() ? workType.trim() : null,
      officeSection: officeSection.trim() ? officeSection.trim() : null,
      additionalNotes: additionalNotes.trim() ? additionalNotes.trim() : null,
      isActive
    };

    try {
      if (isEditing) {
        await facultyService.updateFaculty(editId, payload);
        addToast(`Staff member '${fullName}' updated successfully!`, 'success');
      } else {
        const res = await facultyService.createFaculty(payload);
        const createdFac = res.data;
        addToast(`Staff member '${fullName}' registered successfully with ID ${createdFac?.facultyId || ''}!`, 'success');
      }
      setShowModal(false);
      fetchInitialData();
    } catch (err) {
      const msg = err.response?.data?.message || `Failed to ${isEditing ? 'update' : 'create'} record`;
      addToast(msg, 'error');
      if (!isEditing && (msg.includes('stale') || msg.includes('out of date') || msg.includes('registered'))) {
        fetchNextId(category, departmentId);
      }
    } finally {
      setSubmitting(false);
    }
  };

  // Open Status Confirmation Modal
  const handlePromptStatusChange = (fac) => {
    setStatusTargetFaculty(fac);
    setTargetNewStatus(!fac.isActive);
    setShowStatusModal(true);
  };

  // Cancel Status Change
  const handleCancelStatusChange = () => {
    if (statusLoading) return;
    setShowStatusModal(false);
    setStatusTargetFaculty(null);
  };

  // Confirm Status Change
  const handleConfirmStatusChange = async () => {
    if (!statusTargetFaculty || statusLoading) return;

    setStatusLoading(true);
    try {
      await facultyService.toggleFacultyStatus(statusTargetFaculty.id, targetNewStatus);
      addToast(
        `Staff member '${statusTargetFaculty.fullName}' status changed to ${targetNewStatus ? 'Active' : 'Inactive'}.`,
        'success'
      );
      setShowStatusModal(false);
      setStatusTargetFaculty(null);
      await fetchInitialData();
    } catch (err) {
      console.error('Failed to change staff status', err);
      const msg = err.response?.data?.message || `Failed to change status for ${statusTargetFaculty.fullName}`;
      addToast(msg, 'error');
    } finally {
      setStatusLoading(false);
    }
  };

  // Filter records in memory
  const filtered = facultyList.filter((f) => {
    const q = searchTerm.toLowerCase();
    const matchesSearch =
      !searchTerm ||
      f.fullName?.toLowerCase().includes(q) ||
      f.facultyId?.toLowerCase().includes(q) ||
      f.email?.toLowerCase().includes(q) ||
      f.phone?.toLowerCase().includes(q) ||
      f.designation?.toLowerCase().includes(q);

    const matchesCategory = categoryFilter === 'ALL' || f.category === categoryFilter;
    const matchesDept = departmentFilter === 'ALL' || String(f.departmentId) === String(departmentFilter);
    const matchesStatus = statusFilter === 'ALL' || (statusFilter === 'Active' ? f.isActive : !f.isActive);

    return matchesSearch && matchesCategory && matchesDept && matchesStatus;
  });

  const getCategoryMeta = (catStr) => {
    return STAFF_CATEGORIES.find(c => c.id === catStr) || {
      id: catStr,
      label: catStr || 'Academic / Faculty',
      icon: Users,
      color: '#94a3b8',
      bg: 'rgba(148, 163, 184, 0.15)'
    };
  };

  if (loading) {
    return <LoadingSpinner message="Loading Faculty & Staff Directory..." />;
  }

  return (
    <div className="page-container" style={{ maxWidth: '1440px' }}>
      {/* Header */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.66rem' }}>
            <div style={{
              width: '40px',
              height: '40px',
              borderRadius: '10px',
              backgroundColor: 'var(--primary-light)',
              color: 'var(--primary)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center'
            }}>
              <Users size={22} />
            </div>
            <div>
              <h1 style={{ margin: 0, fontSize: '1.6rem' }}>Faculty & Staff Directory</h1>
              <p className="subtitle" style={{ margin: 0 }}>
                Unified directory portal for academic faculty, hostel, mess, infrastructure, and administrative personnel
              </p>
            </div>
          </div>
        </div>

        <button onClick={openAddModal} className="btn btn-primary" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.4rem', padding: '0.7rem 1.25rem' }}>
          <Plus size={18} />
          <span>Add New Member</span>
        </button>
      </div>

      {error && <ErrorMessage message={error} onRetry={fetchInitialData} />}

      {/* Filter & Search Bar */}
      <div className="card filter-bar" style={{ padding: '1rem 1.25rem', marginBottom: '1.5rem', gap: '0.85rem' }}>
        <div className="search-box">
          <Search size={18} className="search-icon" />
          <input
            type="text"
            className="form-control"
            placeholder="Search by name, email, phone number, staff ID, or designation..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
        </div>

        <div style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap' }}>
          {/* Category Filter */}
          <select
            className="form-control"
            value={categoryFilter}
            onChange={(e) => setCategoryFilter(e.target.value)}
            style={{ minWidth: '180px' }}
          >
            <option value="ALL">All Staff Categories</option>
            {STAFF_CATEGORIES.map(c => (
              <option key={c.id} value={c.id}>{c.label}</option>
            ))}
          </select>

          {/* Department Filter */}
          <select
            className="form-control"
            value={departmentFilter}
            onChange={(e) => setDepartmentFilter(e.target.value)}
            style={{ minWidth: '180px' }}
          >
            <option value="ALL">All Departments</option>
            {departments.map((d) => (
              <option key={d.id} value={d.id}>{d.name}</option>
            ))}
          </select>

          {/* Status Filter */}
          <select
            className="form-control"
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
            style={{ minWidth: '120px' }}
          >
            <option value="ALL">All Status</option>
            <option value="Active">Active</option>
            <option value="Inactive">Inactive</option>
          </select>
        </div>
      </div>

      {/* Table */}
      <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
        <div className="table-container">
          <table className="table">
            <thead>
              <tr>
                <th>ID / Code</th>
                <th>Full Name & Contact</th>
                <th>Staff Category</th>
                <th>Designation / Role</th>
                <th>Department</th>
                <th>Assigned Area / Specialization</th>
                <th>Status</th>
                <th style={{ textAlign: 'right' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {filtered.length === 0 ? (
                <tr>
                  <td colSpan={8} style={{ textAlign: 'center', padding: '3rem 1rem', color: 'var(--text-muted)' }}>
                    No staff or faculty records found matching search filters.
                  </td>
                </tr>
              ) : (
                filtered.map((fac) => {
                  const meta = getCategoryMeta(fac.category);
                  const IconComp = meta.icon;

                  return (
                    <tr key={fac.id}>
                      <td>
                        <span style={{
                          fontFamily: 'monospace',
                          fontWeight: 700,
                          backgroundColor: 'rgba(99, 102, 241, 0.12)',
                          color: 'var(--primary)',
                          padding: '0.2rem 0.55rem',
                          borderRadius: 'var(--radius-sm)'
                        }}>
                          {fac.facultyId}
                        </span>
                      </td>
                      <td>
                        <div style={{ fontWeight: 600 }}>{fac.fullName}</div>
                        <div style={{ fontSize: '0.78rem', color: 'var(--text-muted)', display: 'flex', gap: '0.6rem', marginTop: '0.15rem', flexWrap: 'wrap' }}>
                          <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
                            <Mail size={12} /> {fac.email}
                          </span>
                          {fac.phone && (
                            <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem', color: 'var(--accent-cyan)' }}>
                              <Phone size={12} /> {fac.phone}
                            </span>
                          )}
                        </div>
                      </td>
                      <td>
                        <span style={{
                          display: 'inline-flex',
                          alignItems: 'center',
                          gap: '0.35rem',
                          padding: '0.25rem 0.65rem',
                          borderRadius: '12px',
                          fontSize: '0.78rem',
                          fontWeight: 700,
                          backgroundColor: meta.bg,
                          color: meta.color,
                          border: `1px solid ${meta.color}40`
                        }}>
                          <IconComp size={13} />
                          {fac.category || 'Academic / Faculty'}
                        </span>
                      </td>
                      <td>
                        <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}>
                          <Award size={14} style={{ color: 'var(--accent-amber)' }} />
                          {fac.designation}
                        </span>
                      </td>
                      <td>
                        <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem', color: 'var(--text-muted)' }}>
                          <Building2 size={14} />
                          {fac.departmentName || 'N/A'}
                        </span>
                      </td>
                      <td>
                        <span style={{ fontSize: '0.82rem', color: 'var(--text-main)' }}>
                          {fac.specialization ? `Spec: ${fac.specialization}` : 
                           fac.assignedArea ? `Area: ${fac.assignedArea}` :
                           fac.officeSection ? `Office: ${fac.officeSection}` :
                           fac.workType ? `Work: ${fac.workType}` : 'N/A'}
                          {fac.shift ? ` (${fac.shift})` : ''}
                        </span>
                      </td>
                      <td>
                        <span style={{
                          display: 'inline-flex',
                          alignItems: 'center',
                          gap: '0.3rem',
                          padding: '0.25rem 0.6rem',
                          borderRadius: '12px',
                          fontSize: '0.78rem',
                          fontWeight: 700,
                          backgroundColor: fac.isActive ? 'rgba(34, 197, 94, 0.15)' : 'rgba(239, 68, 68, 0.15)',
                          color: fac.isActive ? '#4ade80' : '#f87171'
                        }}>
                          {fac.isActive ? <CheckCircle2 size={13} /> : <XCircle size={13} />}
                          {fac.isActive ? 'Active' : 'Inactive'}
                        </span>
                      </td>
                      <td style={{ textAlign: 'right' }}>
                        <div style={{ display: 'inline-flex', gap: '0.4rem', justifyContent: 'flex-end' }}>
                          <button
                            onClick={() => openEditModal(fac)}
                            className="btn btn-secondary btn-sm"
                            title="Edit Member Details"
                          >
                            <Edit2 size={13} />
                            <span>Edit</span>
                          </button>
                          <button
                            onClick={() => handlePromptStatusChange(fac)}
                            className={`btn btn-sm ${fac.isActive ? 'btn-secondary' : 'btn-primary'}`}
                            style={{
                              borderColor: fac.isActive ? 'rgba(239, 68, 68, 0.4)' : undefined,
                              color: fac.isActive ? '#f87171' : undefined
                            }}
                            title={fac.isActive ? 'Deactivate Member' : 'Activate Member'}
                          >
                            {fac.isActive ? <UserX size={13} /> : <UserCheck size={13} />}
                            <span>{fac.isActive ? 'Deactivate' : 'Activate'}</span>
                          </button>
                        </div>
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* DYNAMIC ADD / EDIT STAFF MODAL FORM */}
      {showModal && (
        <div className="modal-overlay">
          <div className="modal-content" style={{ maxWidth: '620px', maxHeight: '90vh', overflowY: 'auto' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
              <h2 style={{ fontSize: '1.35rem', margin: 0 }}>
                {isEditing ? 'Edit Staff Member' : 'Add New Staff Member'}
              </h2>
              <button
                type="button"
                onClick={() => setShowModal(false)}
                style={{ background: 'none', border: 'none', color: 'var(--text-muted)', cursor: 'pointer' }}
              >
                <X size={20} />
              </button>
            </div>
            <p className="subtitle" style={{ fontSize: '0.85rem', marginBottom: '1.25rem' }}>
              {isEditing
                ? `Modify staff record and category-specific assignment details for ${fullName}`
                : 'Select staff category to display relevant custom registration fields'}
            </p>

            <form onSubmit={handleSubmit}>
              {/* STEP 1: STAFF CATEGORY SELECTOR */}
              <div className="form-group" style={{
                padding: '1rem',
                backgroundColor: 'rgba(99, 102, 241, 0.1)',
                borderRadius: 'var(--radius-sm)',
                border: '1px solid rgba(99, 102, 241, 0.3)',
                marginBottom: '1.25rem'
              }}>
                <label className="form-label" style={{ color: 'var(--primary)', fontWeight: 700 }}>
                  Step 1: Select Staff Category *
                </label>
                <select
                  className="form-control"
                  value={category}
                  onChange={(e) => handleCategoryChange(e.target.value)}
                  style={{ fontWeight: 600 }}
                  required
                >
                  {STAFF_CATEGORIES.map(c => (
                    <option key={c.id} value={c.id}>{c.label}</option>
                  ))}
                </select>
                <div style={{ fontSize: '0.78rem', color: 'var(--text-muted)', marginTop: '0.4rem' }}>
                  Selecting a category dynamically customizes designation options, shift parameters, and assigned location fields.
                </div>
              </div>

              {/* STEP 2: COMMON FIELDS */}
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                <div className="form-group">
                  <label className="form-label">
                    Staff / Faculty ID (Auto-Generated, Editable) *
                  </label>
                  <input
                    type="text"
                    className="form-control"
                    style={isEditing ? { opacity: 0.75, cursor: 'not-allowed' } : undefined}
                    value={
                      isEditing
                        ? facultyId
                        : (previewLoading
                            ? '[ Generating ID... ]'
                            : (previewError
                                ? '[ Error generating ID ]'
                                : facultyId))
                    }
                    onChange={(e) => {
                      if (!isEditing) {
                        setFacultyId(e.target.value);
                        setIsIdManuallyEdited(true);
                      }
                    }}
                    placeholder="e.g. MSS-BH-001"
                    readOnly={isEditing}
                    disabled={!isEditing && previewLoading}
                    required={!isEditing}
                  />
                  <div style={{ fontSize: '0.78rem', color: 'var(--text-muted)', marginTop: '0.35rem' }}>
                    {isEditing
                      ? 'Staff ID cannot be modified after registration.'
                      : (previewLoading
                          ? 'Fetching next available system ID from backend...'
                          : (previewError
                              ? previewError
                              : (isIdManuallyEdited
                                  ? 'Manually specified ID. Will be validated upon registration.'
                                  : 'Automatically generated system ID based on selected category and department (editable).')))}
                  </div>
                </div>

                <div className="form-group">
                  <label className="form-label">Full Name *</label>
                  <input
                    type="text"
                    className="form-control"
                    placeholder="e.g. Dr. Ramesh Kumar"
                    value={fullName}
                    onChange={(e) => setFullName(e.target.value)}
                    required
                  />
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                <div className="form-group">
                  <label className="form-label">Email Address *</label>
                  <input
                    type="email"
                    className="form-control"
                    placeholder="staff@campus.edu"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Phone Number</label>
                  <input
                    type="text"
                    className="form-control"
                    placeholder="+91 98765 00000"
                    value={phone}
                    onChange={(e) => setPhone(e.target.value)}
                  />
                </div>
              </div>

              <div className="form-group">
                <label className="form-label">Department / Administrative Wing *</label>
                <select
                  className="form-control"
                  value={departmentId}
                  onChange={(e) => handleDepartmentChange(e.target.value)}
                  required
                >
                  <option value="" disabled>-- Select Department --</option>
                  {availableFormDepartments.map((d) => (
                    <option key={d.id} value={d.id}>{d.name}</option>
                  ))}
                </select>
                {category === 'Other Staff' && (
                  <div style={{ fontSize: '0.78rem', color: '#f472b6', marginTop: '0.4rem', fontWeight: 500 }}>
                    ℹ️ For Other Staff, all standard departments plus &ldquo;Other / General Support&rdquo; are eligible.
                  </div>
                )}
              </div>

              {/* STEP 3: DYNAMIC CATEGORY-SPECIFIC FIELDS */}

              {/* A. Academic / Faculty Fields */}
              {category === 'Academic / Faculty' && (
                <div style={{
                  padding: '1rem',
                  backgroundColor: 'var(--bg-input)',
                  borderRadius: 'var(--radius-sm)',
                  border: '1px solid var(--border-color)',
                  marginBottom: '1.25rem'
                }}>
                  <div style={{ fontWeight: 700, fontSize: '0.88rem', color: '#818cf8', marginBottom: '0.75rem' }}>
                    Academic / Faculty Specific Details
                  </div>

                  <div className="form-group">
                    <label className="form-label">Academic Designation *</label>
                    <select
                      className="form-control"
                      value={designation}
                      onChange={(e) => setDesignation(e.target.value)}
                      required
                    >
                      <option value="Professor">Professor</option>
                      <option value="Associate Professor">Associate Professor</option>
                      <option value="Assistant Professor">Assistant Professor</option>
                      <option value="HOD">Head of Department (HOD)</option>
                      <option value="Lab Assistant">Lab Assistant</option>
                      <option value="Other">Other</option>
                    </select>
                  </div>

                  <div className="form-group" style={{ marginBottom: 0 }}>
                    <label className="form-label">Subject / Research Specialization</label>
                    <input
                      type="text"
                      className="form-control"
                      placeholder="e.g. Artificial Intelligence, VLSI, Fluid Mechanics"
                      value={specialization}
                      onChange={(e) => setSpecialization(e.target.value)}
                    />
                  </div>
                </div>
              )}

              {/* B. Hostel Staff Fields */}
              {category === 'Hostel Staff' && (
                <div style={{
                  padding: '1rem',
                  backgroundColor: 'var(--bg-input)',
                  borderRadius: 'var(--radius-sm)',
                  border: '1px solid var(--border-color)',
                  marginBottom: '1.25rem'
                }}>
                  <div style={{ fontWeight: 700, fontSize: '0.88rem', color: '#fbbf24', marginBottom: '0.75rem' }}>
                    Hostel Staff Specific Details
                  </div>

                  <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                    <div className="form-group">
                      <label className="form-label">Hostel Role *</label>
                      <select
                        className="form-control"
                        value={designation}
                        onChange={(e) => setDesignation(e.target.value)}
                        required
                      >
                        <option value="Warden">Warden</option>
                        <option value="Assistant Warden">Assistant Warden</option>
                        <option value="Chief Resident Warden">Chief Resident Warden</option>
                        <option value="Caretaker">Caretaker</option>
                        <option value="Security">Security</option>
                        <option value="Other">Other</option>
                      </select>
                    </div>

                    <div className="form-group">
                      <label className="form-label">Assigned Shift</label>
                      <select
                        className="form-control"
                        value={shift}
                        onChange={(e) => setShift(e.target.value)}
                      >
                        <option value="">-- Select Shift --</option>
                        <option value="Day Shift">Day Shift</option>
                        <option value="Night Shift">Night Shift</option>
                        <option value="Rotational">Rotational Shift</option>
                        <option value="Other">Other</option>
                      </select>
                    </div>
                  </div>

                  <div className="form-group" style={{ marginBottom: 0 }}>
                    <label className="form-label">Assigned Hostel / Residence Block</label>
                    <input
                      type="text"
                      className="form-control"
                      placeholder="e.g. Boys Hostel 1 (Aravali Hall), Girls Hostel 2"
                      value={assignedArea}
                      onChange={(e) => setAssignedArea(e.target.value)}
                    />
                  </div>
                </div>
              )}

              {/* C. Mess Staff Fields */}
              {category === 'Mess Staff' && (
                <div style={{
                  padding: '1rem',
                  backgroundColor: 'var(--bg-input)',
                  borderRadius: 'var(--radius-sm)',
                  border: '1px solid var(--border-color)',
                  marginBottom: '1.25rem'
                }}>
                  <div style={{ fontWeight: 700, fontSize: '0.88rem', color: '#34d399', marginBottom: '0.75rem' }}>
                    Mess Staff Specific Details
                  </div>

                  <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                    <div className="form-group">
                      <label className="form-label">Mess Role *</label>
                      <select
                        className="form-control"
                        value={designation}
                        onChange={(e) => setDesignation(e.target.value)}
                        required
                      >
                        <option value="Mess Manager">Mess Manager</option>
                        <option value="Cook">Cook / Head Chef</option>
                        <option value="Helper">Helper</option>
                        <option value="Cleaning Staff">Cleaning Staff</option>
                        <option value="Other">Other</option>
                      </select>
                    </div>

                    <div className="form-group">
                      <label className="form-label">Dining Shift</label>
                      <select
                        className="form-control"
                        value={shift}
                        onChange={(e) => setShift(e.target.value)}
                      >
                        <option value="">-- Select Shift --</option>
                        <option value="Morning Shift">Morning Shift</option>
                        <option value="Lunch Shift">Lunch Shift</option>
                        <option value="Dinner Shift">Dinner Shift</option>
                        <option value="Full Day">Full Day</option>
                        <option value="Other">Other</option>
                      </select>
                    </div>
                  </div>

                  <div className="form-group" style={{ marginBottom: 0 }}>
                    <label className="form-label">Assigned Mess / Dining Facility</label>
                    <input
                      type="text"
                      className="form-control"
                      placeholder="e.g. Central Dining Hall 1, Girls Hostel Mess"
                      value={assignedArea}
                      onChange={(e) => setAssignedArea(e.target.value)}
                    />
                  </div>
                </div>
              )}

              {/* D. Infrastructure Staff Fields */}
              {category === 'Infrastructure Staff' && (
                <div style={{
                  padding: '1rem',
                  backgroundColor: 'var(--bg-input)',
                  borderRadius: 'var(--radius-sm)',
                  border: '1px solid var(--border-color)',
                  marginBottom: '1.25rem'
                }}>
                  <div style={{ fontWeight: 700, fontSize: '0.88rem', color: '#38bdf8', marginBottom: '0.75rem' }}>
                    Infrastructure Staff Specific Details
                  </div>

                  <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                    <div className="form-group">
                      <label className="form-label">Technical Work Type *</label>
                      <select
                        className="form-control"
                        value={workType}
                        onChange={(e) => {
                          setWorkType(e.target.value);
                          if (!designation) setDesignation(`${e.target.value} Technician`);
                        }}
                      >
                        <option value="">-- Select Trade --</option>
                        <option value="Electrician">Electrician</option>
                        <option value="Plumber">Plumber</option>
                        <option value="Carpenter">Carpenter</option>
                        <option value="Maintenance">Maintenance Technician</option>
                        <option value="Housekeeping">Housekeeping</option>
                        <option value="Other">Other Trade</option>
                      </select>
                    </div>

                    <div className="form-group">
                      <label className="form-label">Shift Schedule</label>
                      <select
                        className="form-control"
                        value={shift}
                        onChange={(e) => setShift(e.target.value)}
                      >
                        <option value="">-- Select Shift --</option>
                        <option value="Day Shift">Day Shift</option>
                        <option value="Night Shift">Night Shift</option>
                        <option value="General Shift">General Shift</option>
                        <option value="On-Call">24/7 On-Call</option>
                        <option value="Other">Other</option>
                      </select>
                    </div>
                  </div>

                  <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                    <div className="form-group" style={{ marginBottom: 0 }}>
                      <label className="form-label">Designation / Role Title *</label>
                      <input
                        type="text"
                        className="form-control"
                        placeholder="e.g. Senior Electrical Technician"
                        value={designation}
                        onChange={(e) => setDesignation(e.target.value)}
                        required
                      />
                    </div>

                    <div className="form-group" style={{ marginBottom: 0 }}>
                      <label className="form-label">Assigned Building / Maintenance Area</label>
                      <input
                        type="text"
                        className="form-control"
                        placeholder="e.g. Substation 2, Main Lab Complex"
                        value={assignedArea}
                        onChange={(e) => setAssignedArea(e.target.value)}
                      />
                    </div>
                  </div>
                </div>
              )}

              {/* E. General Administration Fields */}
              {category === 'General Administration' && (
                <div style={{
                  padding: '1rem',
                  backgroundColor: 'var(--bg-input)',
                  borderRadius: 'var(--radius-sm)',
                  border: '1px solid var(--border-color)',
                  marginBottom: '1.25rem'
                }}>
                  <div style={{ fontWeight: 700, fontSize: '0.88rem', color: '#c084fc', marginBottom: '0.75rem' }}>
                    General Administration Details
                  </div>

                  <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                    <div className="form-group">
                      <label className="form-label">Administrative Designation *</label>
                      <select
                        className="form-control"
                        value={designation}
                        onChange={(e) => setDesignation(e.target.value)}
                        required
                      >
                        <option value="Administrative Officer">Administrative Officer</option>
                        <option value="Office Assistant">Office Assistant</option>
                        <option value="Clerk">Clerk</option>
                        <option value="Accountant">Accountant</option>
                        <option value="Other">Other</option>
                      </select>
                    </div>

                    <div className="form-group">
                      <label className="form-label">Office / Administrative Section</label>
                      <input
                        type="text"
                        className="form-control"
                        placeholder="e.g. Academic Registry, Finance Section"
                        value={officeSection}
                        onChange={(e) => setOfficeSection(e.target.value)}
                      />
                    </div>
                  </div>
                </div>
              )}

              {/* F. Other Staff Fields */}
              {category === 'Other Staff' && (
                <div style={{
                  padding: '1.25rem',
                  backgroundColor: 'var(--bg-input)',
                  borderRadius: 'var(--radius-sm)',
                  border: '1px solid var(--border-color)',
                  marginBottom: '1.25rem'
                }}>
                  <div style={{ fontWeight: 700, fontSize: '0.88rem', color: '#f472b6', marginBottom: '0.75rem', display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                    <span>Other Staff Category Details</span>
                    <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', fontWeight: 500 }}>
                      Suggestions + Custom Entry Supported
                    </span>
                  </div>

                  <div className="form-group" style={{ position: 'relative' }}>
                    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '0.4rem' }}>
                      <label className="form-label" style={{ marginBottom: 0 }}>Role / Designation *</label>
                      <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                        Select a suggestion or type custom
                      </span>
                    </div>

                    <div style={{ position: 'relative' }}>
                      <input
                        type="text"
                        className="form-control"
                        placeholder="e.g. Security Guard, Driver, Electrician, or type custom..."
                        value={designation}
                        onChange={(e) => {
                          setDesignation(e.target.value);
                          setShowSuggestions(true);
                        }}
                        onFocus={() => setShowSuggestions(true)}
                        list="other-staff-designations-datalist"
                        required
                        autoComplete="off"
                        style={{ paddingRight: '2.5rem' }}
                      />
                      {designation ? (
                        <button
                          type="button"
                          onClick={() => {
                            setDesignation('');
                            setShowSuggestions(true);
                          }}
                          title="Clear designation"
                          style={{
                            position: 'absolute',
                            right: '8px',
                            top: '50%',
                            transform: 'translateY(-50%)',
                            background: 'none',
                            border: 'none',
                            color: 'var(--text-muted)',
                            cursor: 'pointer',
                            padding: '4px',
                            display: 'flex',
                            alignItems: 'center'
                          }}
                        >
                          <X size={16} />
                        </button>
                      ) : (
                        <button
                          type="button"
                          onClick={() => setShowSuggestions(!showSuggestions)}
                          title="Toggle suggestions"
                          style={{
                            position: 'absolute',
                            right: '8px',
                            top: '50%',
                            transform: 'translateY(-50%)',
                            background: 'none',
                            border: 'none',
                            color: 'var(--text-muted)',
                            cursor: 'pointer',
                            padding: '4px',
                            display: 'flex',
                            alignItems: 'center'
                          }}
                        >
                          <ChevronDown size={16} />
                        </button>
                      )}
                    </div>

                    <datalist id="other-staff-designations-datalist">
                      {allOtherStaffDesignations.map(desig => (
                        <option key={desig} value={desig} />
                      ))}
                    </datalist>

                    {/* Interactive suggestions dropdown */}
                    {showSuggestions && filteredSuggestions.length > 0 && (
                      <div
                        ref={suggestionsRef}
                        style={{
                          position: 'absolute',
                          top: '100%',
                          left: 0,
                          right: 0,
                          zIndex: 100,
                          backgroundColor: 'var(--bg-surface)',
                          border: '1px solid var(--border-color)',
                          borderRadius: 'var(--radius-sm)',
                          boxShadow: 'var(--shadow-lg)',
                          maxHeight: '190px',
                          overflowY: 'auto',
                          marginTop: '4px'
                        }}
                      >
                        <div style={{ padding: '6px 12px', fontSize: '0.72rem', color: 'var(--text-muted)', borderBottom: '1px solid var(--border-color)', backgroundColor: 'var(--bg-input)', fontWeight: 600 }}>
                          DESIGNATION SUGGESTIONS
                        </div>
                        {filteredSuggestions.map((sug) => {
                          const isCurrent = designation.trim().toLowerCase() === sug.toLowerCase();
                          return (
                            <div
                              key={sug}
                              onClick={() => {
                                setDesignation(sug);
                                setShowSuggestions(false);
                              }}
                              style={{
                                padding: '8px 12px',
                                cursor: 'pointer',
                                fontSize: '0.875rem',
                                color: isCurrent ? 'var(--primary)' : 'var(--text-main)',
                                backgroundColor: isCurrent ? 'var(--primary-light)' : 'transparent',
                                display: 'flex',
                                alignItems: 'center',
                                justifyContent: 'space-between',
                                transition: 'background-color 0.15s ease'
                              }}
                              onMouseEnter={(e) => e.currentTarget.style.backgroundColor = 'var(--bg-surface-hover)'}
                              onMouseLeave={(e) => e.currentTarget.style.backgroundColor = isCurrent ? 'var(--primary-light)' : 'transparent'}
                            >
                              <span>{sug}</span>
                              {isCurrent && (
                                <CheckCircle2 size={14} style={{ color: 'var(--primary)' }} />
                              )}
                            </div>
                          );
                        })}
                      </div>
                    )}

                    {/* Quick Selection Chips */}
                    <div style={{ marginTop: '0.65rem' }}>
                      <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginBottom: '0.4rem', fontWeight: 600 }}>
                        Popular Suggestions (click to apply):
                      </div>
                      <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.35rem' }}>
                        {SUGGESTED_OTHER_DESIGNATIONS.map((sug) => {
                          const isSelected = designation.trim().toLowerCase() === sug.toLowerCase();
                          return (
                            <button
                              key={sug}
                              type="button"
                              onClick={() => {
                                setDesignation(sug);
                                setShowSuggestions(false);
                              }}
                              style={{
                                padding: '3px 10px',
                                borderRadius: '12px',
                                fontSize: '0.75rem',
                                fontWeight: 600,
                                cursor: 'pointer',
                                border: isSelected ? '1px solid var(--primary)' : '1px solid var(--border-color)',
                                backgroundColor: isSelected ? 'var(--primary-light)' : 'var(--bg-surface)',
                                color: isSelected ? 'var(--primary)' : 'var(--text-muted)',
                                transition: 'all 0.15s ease'
                              }}
                            >
                              {isSelected ? '✓ ' : '+ '}{sug}
                            </button>
                          );
                        })}
                      </div>
                    </div>
                  </div>

                  <div className="form-group" style={{ marginBottom: 0 }}>
                    <label className="form-label">Additional Operational Notes (Optional)</label>
                    <textarea
                      className="form-control"
                      placeholder="Specify service area, emergency contact instructions, or duty notes..."
                      value={additionalNotes}
                      onChange={(e) => setAdditionalNotes(e.target.value)}
                      rows={3}
                    />
                  </div>
                </div>
              )}

              {/* STATUS CHECKBOX */}
              <div className="form-group" style={{ marginTop: '1rem' }}>
                <label style={{ display: 'inline-flex', alignItems: 'center', gap: '0.5rem', cursor: 'pointer', fontSize: '0.9rem' }}>
                  <input
                    type="checkbox"
                    checked={isActive}
                    onChange={(e) => setIsActive(e.target.checked)}
                    style={{ width: '16px', height: '16px', accentColor: 'var(--primary)' }}
                  />
                  <span>Active Status (Available for student complaint selection)</span>
                </label>
              </div>

              {/* ACTION BUTTONS */}
              <div style={{ display: 'flex', gap: '0.75rem', justifyContent: 'flex-end', marginTop: '1.5rem' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)} disabled={submitting}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary" disabled={submitting}>
                  {submitting ? (isEditing ? 'Updating...' : 'Saving...') : (isEditing ? 'Save Changes' : `Register ${category}`)}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
      {/* ACTIVATE / DEACTIVATE CONFIRMATION MODAL */}
      {showStatusModal && statusTargetFaculty && (
        <div className="modal-overlay" role="dialog" aria-modal="true" aria-labelledby="staff-status-modal-title">
          <div className="modal-content" style={{ maxWidth: '480px', width: '100%' }}>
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
                <h3 id="staff-status-modal-title" style={{ margin: 0, fontSize: '1.15rem' }}>
                  {targetNewStatus ? 'Activate Staff Member' : 'Deactivate Staff Member'}
                </h3>
                <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                  {statusTargetFaculty.facultyId ? `${statusTargetFaculty.facultyId} • ` : ''}{statusTargetFaculty.fullName}
                </span>
              </div>
            </div>

            <p style={{ fontSize: '0.88rem', color: 'var(--text-main)', lineHeight: 1.5, marginBottom: '1.25rem' }}>
              {targetNewStatus ? (
                <>
                  Are you sure you want to <strong>activate</strong> staff member <strong>{statusTargetFaculty.fullName}</strong>?
                  The staff member will be active in the directory, available for complaint assignments, and their matching login account will be reactivated.
                </>
              ) : (
                <>
                  Are you sure you want to <strong>deactivate</strong> staff member <strong>{statusTargetFaculty.fullName}</strong>?
                  The staff member will be marked inactive, removed from active complaint assignment routing, and will be immediately blocked from logging in.
                  <br /><br />
                  <span style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
                    * All existing complaints, historical assignments, feedback, and department records will remain completely preserved.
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
                onClick={handleCancelStatusChange}
                disabled={statusLoading}
                id="staff-status-cancel-btn"
              >
                Cancel
              </button>
              <button
                type="button"
                className={targetNewStatus ? 'btn btn-primary' : 'btn btn-danger'}
                style={!targetNewStatus ? { backgroundColor: '#dc2626', borderColor: '#dc2626', color: '#fff' } : {}}
                onClick={handleConfirmStatusChange}
                disabled={statusLoading}
                id="staff-status-confirm-btn"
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

export default FacultyDirectoryPage;
