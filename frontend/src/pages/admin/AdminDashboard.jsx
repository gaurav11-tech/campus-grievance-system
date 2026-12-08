import React, { useState, useEffect } from 'react';
import adminService from '../../services/adminService';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import ErrorMessage from '../../components/common/ErrorMessage';
import { useNotification } from '../../context/NotificationContext';
import { 
  BarChart3, 
  AlertTriangle, 
  CheckCircle2, 
  Clock, 
  Star, 
  Zap, 
  Building2, 
  PieChart,
  Calendar,
  Filter,
  RotateCcw,
  UserX,
  UserCheck
} from 'lucide-react';

const AdminDashboard = () => {
  const [analytics, setAnalytics] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [triggering, setTriggering] = useState(false);

  const [fromDate, setFromDate] = useState('');
  const [toDate, setToDate] = useState('');

  const { addToast } = useNotification();

  const fetchAnalytics = async () => {
    setLoading(true);
    setError(null);
    try {
      const fromIso = fromDate ? new Date(fromDate).toISOString() : null;
      const toIso = toDate ? new Date(toDate).toISOString() : null;
      const res = await adminService.getAnalyticsSummary(fromIso, toIso);
      setAnalytics(res.data);
    } catch (err) {
      console.error('Failed to load admin analytics summary', err);
      setError(err.response?.data?.message || 'Failed to load admin analytics summary');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAnalytics();
  }, []);

  const handleApplyFilter = (e) => {
    e.preventDefault();
    fetchAnalytics();
  };

  const handleResetFilter = () => {
    setFromDate('');
    setToDate('');
    fetchAnalytics();
  };

  const handleManualSlaTrigger = async () => {
    setTriggering(true);
    try {
      await adminService.triggerSlaEscalation();
      addToast('SLA Escalation background job executed successfully!', 'success');
      await fetchAnalytics();
    } catch (err) {
      addToast('Failed to execute SLA Escalation job', 'error');
    } finally {
      setTriggering(false);
    }
  };

  if (loading && !analytics) {
    return <LoadingSpinner message="Loading institution analytics summary..." />;
  }

  const summary = analytics?.summaryCards || analytics || {};
  const categories = analytics?.complaintsByCategory || [];
  const departmentEscalations = analytics?.escalationsByDepartment || analytics?.departmentEscalations || [];
  const metrics = analytics?.resolutionMetrics || analytics || {};

  const total = summary.totalComplaints || analytics?.totalComplaints || 0;

  return (
    <div className="page-container">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h1>Institution Analytics & Governance</h1>
          <p className="subtitle">System-wide complaint monitoring, SLA accountability, and satisfaction metrics</p>
        </div>

        <button
          onClick={handleManualSlaTrigger}
          className="btn btn-danger"
          disabled={triggering}
          title="Run background SLA check for overdue complaints"
          style={{ display: 'inline-flex', alignItems: 'center', gap: '0.5rem' }}
        >
          <Zap size={18} />
          <span>{triggering ? 'Running SLA Check...' : 'Run SLA Escalation Job'}</span>
        </button>
      </div>

      {error && <ErrorMessage message={error} onRetry={fetchAnalytics} />}

      {/* Date Filter Toolbar */}
      <div className="card" style={{ padding: '1rem 1.25rem', marginBottom: '1.5rem' }}>
        <form onSubmit={handleApplyFilter} style={{ display: 'flex', alignItems: 'center', gap: '1rem', flexWrap: 'wrap' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontSize: '0.9rem', fontWeight: 600, color: '#334155' }}>
            <Calendar size={18} style={{ color: '#4f46e5' }} />
            <span>Filter Analytics by Date Range:</span>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <label style={{ fontSize: '0.85rem', color: '#64748b' }}>From:</label>
            <input
              type="date"
              className="form-control"
              value={fromDate}
              onChange={(e) => setFromDate(e.target.value)}
              style={{ width: '160px', padding: '0.4rem 0.6rem' }}
            />
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <label style={{ fontSize: '0.85rem', color: '#64748b' }}>To:</label>
            <input
              type="date"
              className="form-control"
              value={toDate}
              onChange={(e) => setToDate(e.target.value)}
              style={{ width: '160px', padding: '0.4rem 0.6rem' }}
            />
          </div>

          <div style={{ display: 'flex', gap: '0.5rem' }}>
            <button type="submit" className="btn btn-primary btn-sm" style={{ display: 'inline-flex', alignItems: 'center', gap: '4px' }}>
              <Filter size={14} /> Filter
            </button>
            {(fromDate || toDate) && (
              <button type="button" onClick={handleResetFilter} className="btn btn-secondary btn-sm">
                Reset
              </button>
            )}
          </div>
        </form>
      </div>

      {/* Primary Summary Cards */}
      <div className="grid-stats">
        <div className="stat-card">
          <div className="stat-icon" style={{ backgroundColor: 'rgba(99, 102, 241, 0.15)', color: '#6366f1' }}>
            <BarChart3 size={24} />
          </div>
          <div className="stat-info">
            <div className="stat-value">{summary.totalComplaints || 0}</div>
            <div className="stat-label">Total Complaints</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon" style={{ backgroundColor: 'rgba(245, 158, 11, 0.15)', color: '#f59e0b' }}>
            <Clock size={24} />
          </div>
          <div className="stat-info">
            <div className="stat-value">{summary.inProgressCount || 0}</div>
            <div className="stat-label">In-Progress</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon" style={{ backgroundColor: 'rgba(16, 185, 129, 0.15)', color: '#10b981' }}>
            <CheckCircle2 size={24} />
          </div>
          <div className="stat-info">
            <div className="stat-value">{summary.resolvedCount || 0}</div>
            <div className="stat-label">Resolved</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon" style={{ backgroundColor: 'rgba(244, 63, 94, 0.15)', color: '#f43f5e' }}>
            <AlertTriangle size={24} />
          </div>
          <div className="stat-info">
            <div className="stat-value">{summary.escalatedCount || 0}</div>
            <div className="stat-label">Overdue Escalations</div>
          </div>
        </div>


        <div className="stat-card">
          <div className="stat-icon" style={{ backgroundColor: 'rgba(236, 72, 153, 0.15)', color: '#ec4899' }}>
            <UserX size={24} />
          </div>
          <div className="stat-info">
            <div className="stat-value">{analytics?.unassignedCount || 0}</div>
            <div className="stat-label">Unassigned Complaints</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon" style={{ backgroundColor: 'rgba(234, 179, 8, 0.15)', color: '#eab308' }}>
            <Star size={24} />
          </div>
          <div className="stat-info">
            <div className="stat-value">
              {metrics.averageFeedbackRating ? metrics.averageFeedbackRating.toFixed(1) : '0.0'} / 5.0
            </div>
            <div className="stat-label">Satisfaction Rating</div>
          </div>
        </div>
      </div>

      {/* Additional Metrics Banner */}
      <div className="card" style={{ marginTop: '1.5rem', background: 'linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%)', color: '#ffffff' }}>
        <h3 style={{ color: '#ffffff', marginBottom: '1rem' }}>Resolution Performance Metrics</h3>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '1.5rem' }}>
          <div>
            <div style={{ fontSize: '0.85rem', opacity: 0.9 }}>Resolution Rate</div>
            <div style={{ fontSize: '1.8rem', fontWeight: 800 }}>
              {metrics.resolutionRatePercentage ? metrics.resolutionRatePercentage.toFixed(1) : '0.0'}%
            </div>
          </div>
          <div>
            <div style={{ fontSize: '0.85rem', opacity: 0.9 }}>Average Resolution Time</div>
            <div style={{ fontSize: '1.8rem', fontWeight: 800 }}>
              {metrics.averageResolutionTimeHours ? `${(metrics.averageResolutionTimeHours / 24.0).toFixed(1)} days (${metrics.averageResolutionTimeHours.toFixed(1)} hrs)` : '0.0 hrs'}
            </div>
          </div>
          <div>
            <div style={{ fontSize: '0.85rem', opacity: 0.9 }}>Raised / Assigned Ratio</div>
            <div style={{ fontSize: '1.8rem', fontWeight: 800 }}>
              {summary.raisedCount || 0} / {summary.assignedCount || 0}
            </div>
          </div>
        </div>
      </div>

      {/* Breakdown Panels */}
      <div className="grid-2col" style={{ marginTop: '1.5rem' }}>
        {/* Category Breakdown */}
        <div className="card">
          <h3 style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1.25rem' }}>
            <PieChart size={20} style={{ color: 'var(--primary)' }} />
            Category Analytics
          </h3>

          {categories.length === 0 ? (
            <p className="subtitle">No category data available.</p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
              {categories.map((item, idx) => {
                const catName = item.category || item.categoryName || `Category ${idx+1}`;
                const percentage = total > 0 ? Math.round((item.count / total) * 100) : 0;
                return (
                  <div key={catName}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem', marginBottom: '0.25rem' }}>
                      <span style={{ fontWeight: 600 }}>{catName}</span>
                      <span style={{ color: 'var(--text-muted)' }}>{item.count} complaints ({percentage}%)</span>
                    </div>
                    <div style={{ height: '8px', backgroundColor: 'var(--bg-input)', borderRadius: '4px', overflow: 'hidden' }}>
                      <div style={{
                        height: '100%',
                        width: `${percentage}%`,
                        backgroundColor: 'var(--primary)',
                        borderRadius: '4px'
                      }}></div>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>

        {/* Department Escalations */}
        <div className="card">
          <h3 style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1.25rem' }}>
            <Building2 size={20} style={{ color: 'var(--accent-cyan, #06b6d4)' }} />
            Department Escalations
          </h3>

          {departmentEscalations.length === 0 ? (
            <p className="subtitle">No department escalation data available.</p>
          ) : (
            <div className="table-container">
              <table className="table">
                <thead>
                  <tr>
                    <th>Department</th>
                    <th>Escalated Complaints</th>
                  </tr>
                </thead>
                <tbody>
                  {departmentEscalations.map((dept, idx) => {
                    const deptName = dept.department || dept.departmentName || `Department ${idx+1}`;
                    const count = dept.count ?? dept.escalationCount ?? 0;
                    return (
                      <tr key={deptName}>
                        <td style={{ fontWeight: 600 }}>{deptName}</td>
                        <td>
                          {count > 0 ? (
                            <span style={{ color: '#ef4444', fontWeight: 700 }}>
                              {count} overdue
                            </span>
                          ) : (
                            <span style={{ color: '#10b981', fontWeight: 600 }}>0</span>
                          )}
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>

      {/* Faculty Workload & Accountability */}
      <div className="card" style={{ marginTop: '1.5rem' }}>
        <h3 style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1.25rem' }}>
          <UserCheck size={20} style={{ color: 'var(--primary)' }} />
          Faculty Workload & Accountability
        </h3>

        {(!analytics?.facultyWorkload || analytics.facultyWorkload.length === 0) ? (
          <p className="subtitle">No faculty workload data available for the selected date range.</p>
        ) : (
          <div className="table-container">
            <table className="table">
              <thead>
                <tr>
                  <th>Faculty Name</th>
                  <th>Code</th>
                  <th>Department</th>
                  <th>Total Assigned</th>
                  <th>Pending</th>
                  <th>Resolved</th>
                  <th>Status / Load</th>
                </tr>
              </thead>
              <tbody>
                {analytics.facultyWorkload.map((item) => {
                  const pending = item.pendingCount || 0;
                  let loadBadge = (
                    <span style={{ fontSize: '0.75rem', padding: '0.2rem 0.5rem', borderRadius: '4px', fontWeight: 700, backgroundColor: 'rgba(16, 185, 129, 0.15)', color: '#10b981' }}>
                      Clear
                    </span>
                  );
                  if (pending > 3) {
                    loadBadge = (
                      <span style={{ fontSize: '0.75rem', padding: '0.2rem 0.5rem', borderRadius: '4px', fontWeight: 700, backgroundColor: 'rgba(239, 68, 68, 0.15)', color: '#ef4444' }}>
                        High Load ({pending})
                      </span>
                    );
                  } else if (pending > 0) {
                    loadBadge = (
                      <span style={{ fontSize: '0.75rem', padding: '0.2rem 0.5rem', borderRadius: '4px', fontWeight: 700, backgroundColor: 'rgba(245, 158, 11, 0.15)', color: '#f59e0b' }}>
                        Active ({pending})
                      </span>
                    );
                  }

                  return (
                    <tr key={item.facultyId || item.facultyCode || item.facultyName}>
                      <td style={{ fontWeight: 600 }}>{item.facultyName}</td>
                      <td>
                        <span style={{ fontSize: '0.8rem', background: 'rgba(99, 102, 241, 0.1)', color: 'var(--primary)', padding: '0.2rem 0.4rem', borderRadius: '4px', fontWeight: 600 }}>
                          {item.facultyCode || 'N/A'}
                        </span>
                      </td>
                      <td>{item.departmentName}</td>
                      <td style={{ fontWeight: 700 }}>{item.totalAssigned || 0}</td>
                      <td style={{ color: pending > 0 ? '#f59e0b' : 'inherit', fontWeight: pending > 0 ? 700 : 400 }}>
                        {item.pendingCount || 0}
                      </td>
                      <td style={{ color: '#10b981', fontWeight: 600 }}>
                        {item.resolvedCount || 0}
                      </td>
                      <td>{loadBadge}</td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default AdminDashboard;
