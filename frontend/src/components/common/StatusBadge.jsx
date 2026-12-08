import React from 'react';

const StatusBadge = ({ status, priority }) => {
  const value = status || priority || 'UNKNOWN';
  const formattedText = value.replace(/_/g, ' ');

  const getStyle = () => {
    switch (value.toUpperCase()) {
      case 'RAISED':
        return { backgroundColor: '#e0f2fe', color: '#0369a1', border: '1px solid #bae6fd' };
      case 'ASSIGNED':
        return { backgroundColor: '#fef3c7', color: '#b45309', border: '1px solid #fde68a' };
      case 'IN_PROGRESS':
        return { backgroundColor: '#dbeafe', color: '#1d4ed8', border: '1px solid #bfdbfe' };
      case 'RESOLVED':
        return { backgroundColor: '#dcfce7', color: '#15803d', border: '1px solid #bbf7d0' };
      case 'ESCALATED':
        return { backgroundColor: '#ffe4e6', color: '#be123c', border: '1px solid #fecdd3' };
      case 'HIGH':
      case 'URGENT':
        return { backgroundColor: '#fef2f2', color: '#dc2626', border: '1px solid #fecaca' };
      case 'MEDIUM':
        return { backgroundColor: '#fffbeb', color: '#d97706', border: '1px solid #fef3c7' };
      case 'LOW':
        return { backgroundColor: '#f0fdf4', color: '#16a34a', border: '1px solid #bbf7d0' };
      case 'ACTIVE':
        return { backgroundColor: '#dcfce7', color: '#15803d', border: '1px solid #bbf7d0' };
      case 'INACTIVE':
        return { backgroundColor: '#fee2e2', color: '#b91c1c', border: '1px solid #fca5a5' };
      default:
        return { backgroundColor: '#f3f4f6', color: '#4b5563', border: '1px solid #e5e7eb' };
    }
  };

  return (
    <span
      style={{
        padding: '3px 10px',
        borderRadius: '12px',
        fontSize: '0.75rem',
        fontWeight: 700,
        display: 'inline-block',
        textTransform: 'uppercase',
        letterSpacing: '0.03em',
        ...getStyle()
      }}
    >
      {formattedText}
    </span>
  );
};

export default StatusBadge;
