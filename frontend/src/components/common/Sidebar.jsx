import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { 
  LayoutDashboard, 
  FilePlus, 
  ListFilter, 
  AlertTriangle, 
  Building2, 
  Users, 
  BarChart3,
  GraduationCap
} from 'lucide-react';

const Sidebar = () => {
  const { user } = useAuth();
  if (!user) return null;

  const role = user.role;

  const navItems = {
    STUDENT: [
      { path: '/student/dashboard', label: 'Dashboard', icon: LayoutDashboard },
      { path: '/student/create-complaint', label: 'Submit Complaint', icon: FilePlus },
      { path: '/student/my-complaints', label: 'My Complaints', icon: ListFilter },
    ],
    STAFF: [
      { path: '/staff/dashboard', label: 'Assigned Complaints', icon: LayoutDashboard },
    ],
    ADMIN: [
      { path: '/admin/dashboard', label: 'Analytics Dashboard', icon: BarChart3 },
      { path: '/admin/all-complaints', label: 'All Complaints', icon: ListFilter },
      { path: '/admin/escalated-complaints', label: 'Escalated Complaints', icon: AlertTriangle },
      { path: '/admin/departments', label: 'Departments', icon: Building2 },
      { path: '/admin/faculty', label: 'Faculty Directory', icon: GraduationCap },
      { path: '/admin/users', label: 'User Directory', icon: Users },
    ],
  };

  const currentNav = navItems[role] || [];

  return (
    <aside style={{
      width: '240px',
      backgroundColor: 'var(--bg-surface)',
      borderRight: '1px solid var(--border-color)',
      padding: '1.5rem 1rem',
      display: 'flex',
      flexDirection: 'column',
      gap: '0.5rem',
      flexShrink: 0
    }}>
      <div style={{ fontSize: '0.75rem', fontWeight: 700, color: 'var(--text-muted)', padding: '0 0.75rem', marginBottom: '0.5rem', letterSpacing: '0.05em' }}>
        MENU ({role})
      </div>

      {currentNav.map((item) => {
        const Icon = item.icon;
        return (
          <NavLink
            key={item.path}
            to={item.path}
            style={({ isActive }) => ({
              display: 'flex',
              alignItems: 'center',
              gap: '0.75rem',
              padding: '0.75rem 1rem',
              borderRadius: 'var(--radius-sm)',
              fontSize: '0.9rem',
              fontWeight: 600,
              color: isActive ? 'white' : 'var(--text-muted)',
              backgroundColor: isActive ? 'var(--primary)' : 'transparent',
              transition: 'all 0.2s'
            })}
          >
            <Icon size={18} />
            <span>{item.label}</span>
          </NavLink>
        );
      })}
    </aside>
  );
};

export default Sidebar;
