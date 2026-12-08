import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import complaintService from '../../services/complaintService';
import facultyService from '../../services/facultyService';
import { useNotification } from '../../context/NotificationContext';
import { Send, Upload, ArrowLeft, UserCheck, AlertCircle, Info, CheckCircle2 } from 'lucide-react';

const CATEGORY_SUBTYPES = {
  ACADEMIC: {
    label: 'Academic',
    staffCategory: 'Academic / Faculty',
    personSubtype: 'Complaint Against Faculty',
    subtypes: ['General Academic Issue', 'Complaint Against Faculty']
  },
  HOSTEL: {
    label: 'Hostel',
    staffCategory: 'Hostel Staff',
    personSubtype: 'Complaint Against Hostel Staff',
    subtypes: ['Hostel Cleanliness', 'Hostel Maintenance', 'Room Issue', 'Complaint Against Hostel Staff']
  },
  MESS: {
    label: 'Mess',
    staffCategory: 'Mess Staff',
    personSubtype: 'Complaint Against Mess Staff',
    subtypes: ['Food Quality', 'Hygiene', 'Food Timing', 'Complaint Against Mess Staff']
  },
  INFRASTRUCTURE: {
    label: 'Infrastructure',
    staffCategory: 'Infrastructure Staff',
    personSubtype: 'Complaint Against Maintenance Staff',
    subtypes: ['Electricity', 'Water Supply', 'Classroom / Lab Maintenance', 'Complaint Against Maintenance Staff']
  },
  OTHER: {
    label: 'Other',
    staffCategory: 'Other Staff',
    personSubtype: 'Complaint Against Other Staff',
    subtypes: ['General Issue', 'Complaint Against Other Staff']
  }
};

const CreateComplaintPage = () => {
  const [categories, setCategories] = useState([]);
  const [title, setTitle] = useState('');
  const [categoryId, setCategoryId] = useState('');
  const [subtype, setSubtype] = useState('');
  const [selectedFacultyId, setSelectedFacultyId] = useState('');
  const [activeStaffList, setActiveStaffList] = useState([]);
  const [loadingStaff, setLoadingStaff] = useState(false);
  const [description, setDescription] = useState('');
  const [priority, setPriority] = useState('MEDIUM');
  const [photo, setPhoto] = useState(null);
  const [photoPreview, setPhotoPreview] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const { addToast } = useNotification();
  const navigate = useNavigate();

  // Load Categories on mount
  useEffect(() => {
    const initCategories = async () => {
      try {
        const catRes = await complaintService.getCategories();
        const cats = catRes.data || [];
        setCategories(cats);
        if (cats.length > 0) {
          const firstCatId = String(cats[0].id);
          setCategoryId(firstCatId);
          // Set initial subtype for first category
          const catKey = cats[0].name.toUpperCase();
          const catMeta = CATEGORY_SUBTYPES[catKey] || CATEGORY_SUBTYPES.OTHER;
          setSubtype(catMeta.subtypes[0]);
        }
      } catch (err) {
        console.error('Failed to load complaint categories', err);
      }
    };
    initCategories();
  }, []);

  const selectedCategoryObj = categories.find((c) => String(c.id) === String(categoryId));
  const categoryKey = selectedCategoryObj ? selectedCategoryObj.name.toUpperCase() : 'OTHER';
  const categoryMeta = CATEGORY_SUBTYPES[categoryKey] || CATEGORY_SUBTYPES.OTHER;

  const isPersonComplaint = subtype && subtype.toLowerCase().includes('complaint against');

  // Load active staff members whenever category or person complaint status changes
  useEffect(() => {
    if (!isPersonComplaint) {
      setActiveStaffList([]);
      setSelectedFacultyId('');
      return;
    }

    const targetDeptId = selectedCategoryObj?.defaultDepartment?.id || selectedCategoryObj?.defaultDepartmentId;

    if (!targetDeptId) {
      setActiveStaffList([]);
      setSelectedFacultyId('');
      return;
    }

    const fetchStaff = async () => {
      setLoadingStaff(true);
      try {
        let staffData = [];
        if (subtype === 'Complaint Against Other Staff') {
          const staffRes = await facultyService.getActiveFaculty({ category: 'Other Staff' });
          staffData = staffRes.data || [];
        } else {
          const staffRes = await facultyService.getActiveFaculty({ departmentId: targetDeptId });
          staffData = staffRes.data || [];
        }
        setActiveStaffList(staffData);
      } catch (err) {
        console.error('Failed to load staff for person selection', err);
        addToast('Failed to load active staff members for selection', 'error');
      } finally {
        setLoadingStaff(false);
      }
    };

    fetchStaff();
  }, [categoryId, subtype, isPersonComplaint, selectedCategoryObj]);

  const handleCategoryChange = (newCatId) => {
    setCategoryId(newCatId);
    setSelectedFacultyId('');
    
    const newCatObj = categories.find(c => String(c.id) === String(newCatId));
    const newKey = newCatObj ? newCatObj.name.toUpperCase() : 'OTHER';
    const newMeta = CATEGORY_SUBTYPES[newKey] || CATEGORY_SUBTYPES.OTHER;
    
    // Default to first subtype (general issue) for new category
    setSubtype(newMeta.subtypes[0]);
  };

  const handleSubtypeChange = (newSubtype) => {
    setSubtype(newSubtype);
    if (!newSubtype.toLowerCase().includes('complaint against')) {
      setSelectedFacultyId('');
    }
  };

  const handlePhotoChange = (e) => {
    const file = e.target.files[0];
    if (file) {
      if (file.size > 5 * 1024 * 1024) {
        addToast('Photo size must be less than 5 MB', 'error');
        return;
      }
      setPhoto(file);
      setPhotoPreview(URL.createObjectURL(file));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!title.trim() || !description.trim() || !categoryId) {
      addToast('Please fill in all required fields (*)', 'error');
      return;
    }

    if (isPersonComplaint && !selectedFacultyId) {
      addToast('Please select a staff or faculty member for this complaint subtype', 'error');
      return;
    }

    setSubmitting(true);
    try {
      const formData = new FormData();
      formData.append('title', title.trim());
      formData.append('categoryId', categoryId);
      formData.append('description', description.trim());
      formData.append('priority', priority);
      if (subtype) {
        formData.append('subtype', subtype);
      }
      if (isPersonComplaint && selectedFacultyId) {
        formData.append('facultyId', selectedFacultyId);
      }
      if (photo) {
        formData.append('photo', photo);
      }

      const res = await complaintService.createComplaint(formData);
      const data = res.data;
      addToast(`Grievance Ticket ${data.ticketNumber} submitted and routed to ${data.departmentName}!`, 'success');
      navigate('/student/my-complaints');
    } catch (err) {
      const errorMsg = err.response?.data?.message || 'Failed to submit complaint';
      addToast(errorMsg, 'error');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="page-container" style={{ maxWidth: '820px' }}>
      <button onClick={() => navigate(-1)} className="btn btn-secondary btn-sm" style={{ marginBottom: '1.5rem', display: 'inline-flex', alignItems: 'center', gap: '0.4rem' }}>
        <ArrowLeft size={16} />
        <span>Back to Complaints</span>
      </button>

      <div className="card">
        <h1>Submit New Campus Grievance</h1>
        <p className="subtitle">Select complaint category and subtype to specify your grievance details</p>

        <form onSubmit={handleSubmit}>
          {/* Title */}
          <div className="form-group">
            <label className="form-label">Grievance Title *</label>
            <input
              type="text"
              className="form-control"
              placeholder="e.g. Wi-Fi connection dropping in Hostel Block C / Uncooked food served in Mess"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              required
              minLength={5}
              maxLength={150}
            />
          </div>

          {/* Category & Priority */}
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
            <div className="form-group">
              <label className="form-label">Complaint Category *</label>
              <select
                className="form-control"
                value={categoryId}
                onChange={(e) => handleCategoryChange(e.target.value)}
                required
              >
                {categories.map((cat) => (
                  <option key={cat.id} value={cat.id}>
                    {cat.name} (Routes to {cat.defaultDepartment?.name})
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Priority Level</label>
              <select
                className="form-control"
                value={priority}
                onChange={(e) => setPriority(e.target.value)}
              >
                <option value="LOW">LOW</option>
                <option value="MEDIUM">MEDIUM (Standard)</option>
                <option value="HIGH">HIGH</option>
                <option value="URGENT">URGENT</option>
              </select>
            </div>
          </div>

          {/* Dynamic Subtype & Person Selection Section */}
          <div className="form-group" style={{
            background: 'rgba(99, 102, 241, 0.06)',
            padding: '1.25rem',
            borderRadius: 'var(--radius-sm)',
            border: '1px solid rgba(99, 102, 241, 0.25)',
            marginBottom: '1.25rem'
          }}>
            {/* Step 2: Subtype Selection */}
            <div className="form-group" style={{ marginBottom: isPersonComplaint ? '1.25rem' : 0 }}>
              <label className="form-label" style={{ display: 'flex', alignItems: 'center', gap: '0.4rem', color: 'var(--primary)', fontWeight: 700 }}>
                <UserCheck size={18} />
                <span>Select {categoryMeta.label} Subtype *</span>
              </label>
              <select
                className="form-control"
                value={subtype}
                onChange={(e) => handleSubtypeChange(e.target.value)}
                required
              >
                {categoryMeta.subtypes.map((sub) => (
                  <option key={sub} value={sub}>{sub}</option>
                ))}
              </select>
            </div>

            {/* Step 3: Person Selection (Only shown for person-related complaints) */}
            {isPersonComplaint && (
              <div className="form-group" style={{ marginBottom: 0 }}>
                <label className="form-label" style={{ fontWeight: 700, color: 'var(--text-main)' }}>
                  Select Staff / Faculty Member *
                </label>
                {loadingStaff ? (
                  <div style={{ padding: '0.75rem', fontSize: '0.88rem', color: 'var(--text-muted)' }}>
                    Loading active {categoryMeta.staffCategory} personnel from unified directory...
                  </div>
                ) : activeStaffList.length > 0 ? (
                  <select
                    className="form-control"
                    value={selectedFacultyId}
                    onChange={(e) => setSelectedFacultyId(e.target.value)}
                    required
                  >
                    <option value="">-- Select {categoryMeta.staffCategory} Member --</option>
                    {activeStaffList.map((fac) => (
                      <option key={fac.id} value={fac.id}>
                        {fac.fullName} ({fac.facultyId ? fac.facultyId + ' - ' : ''}{fac.designation}{fac.departmentName ? `, ${fac.departmentName}` : ''}{fac.assignedArea ? ` | ${fac.assignedArea}` : ''})
                      </option>
                    ))}
                  </select>
                ) : (
                  <div style={{ color: '#ef4444', fontSize: '0.85rem', padding: '0.65rem 0.85rem', background: 'rgba(239, 68, 68, 0.1)', borderRadius: 'var(--radius-sm)', border: '1px solid rgba(239, 68, 68, 0.2)' }}>
                    No active staff members found in directory for category: {categoryMeta.staffCategory}. Please ask Admin to register staff members in the directory.
                  </div>
                )}
              </div>
            )}
          </div>


          {/* Description */}
          <div className="form-group">
            <label className="form-label">Detailed Description *</label>
            <textarea
              className="form-control"
              placeholder="Describe the problem clearly, specifying relevant room number, block, date, and impact..."
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              required
              minLength={10}
              rows={4}
            ></textarea>
          </div>

          {/* File Upload */}
          <div className="form-group">
            <label className="form-label">Optional Photo Attachment (Max 5 MB)</label>
            <input
              type="file"
              accept="image/jpeg,image/png,image/webp"
              onChange={handlePhotoChange}
              style={{ display: 'none' }}
              id="photo-upload"
            />
            <label htmlFor="photo-upload" className="btn btn-secondary" style={{ cursor: 'pointer', display: 'inline-flex', alignItems: 'center', gap: '0.5rem' }}>
              <Upload size={18} />
              <span>{photo ? photo.name : 'Choose Image File'}</span>
            </label>

            {photoPreview && (
              <div style={{ marginTop: '1rem' }}>
                <img
                  src={photoPreview}
                  alt="Attachment Preview"
                  style={{ maxHeight: '180px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border-color)' }}
                />
              </div>
            )}
          </div>

          <button
            type="submit"
            className="btn btn-primary"
            style={{ width: '100%', marginTop: '1rem', padding: '0.85rem', display: 'inline-flex', justifyContent: 'center', alignItems: 'center', gap: '0.5rem' }}
            disabled={submitting}
          >
            <Send size={18} />
            <span>{submitting ? 'Submitting Grievance...' : 'Submit & Route Grievance'}</span>
          </button>
        </form>
      </div>
    </div>
  );
};

export default CreateComplaintPage;
