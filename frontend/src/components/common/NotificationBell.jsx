

import React, { useState, useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { Bell, CheckCheck, Circle } from 'lucide-react';
import notificationService from '../../services/notificationService';
import { useAuth } from '../../context/AuthContext';

const NotificationBell = () => {
  const [unreadCount, setUnreadCount] = useState(0);
  const [notifications, setNotifications] = useState([]);
  const [isOpen, setIsOpen] = useState(false);
  const dropdownRef = useRef(null);
  const navigate = useNavigate();
  const { user } = useAuth();

  const fetchNotificationData = async () => {
    try {
      const [countRes, listRes] = await Promise.all([
        notificationService.getUnreadCount(),
        notificationService.getUserNotifications()
      ]);
      setUnreadCount(countRes.data || 0);
      setNotifications(listRes.data || []);
    } catch (err) {
      console.error('Failed to fetch notifications:', err);
    }
  };

  useEffect(() => {
    fetchNotificationData();
    const interval = setInterval(fetchNotificationData, 30000); // refresh every 30s
    return () => clearInterval(interval);
  }, []);

  useEffect(() => {
    const handleClickOutside = (event) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        setIsOpen(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const handleMarkAsRead = async (id, e) => {
    if (e) e.stopPropagation();
    try {
      await notificationService.markAsRead(id);
      fetchNotificationData();
    } catch (err) {
      console.error('Failed to mark notification read:', err);
    }
  };

  const handleMarkAllAsRead = async () => {
    try {
      await notificationService.markAllAsRead();
      fetchNotificationData();
    } catch (err) {
      console.error('Failed to mark all read:', err);
    }
  };

  const handleNotificationClick = async (item, e) => {
    const isItemRead = item.isRead ?? item.read ?? false;
    if (!isItemRead) {
      try {
        await notificationService.markAsRead(item.id);
        fetchNotificationData();
      } catch (err) {
        console.error('Failed to mark notification as read:', err);
      }
    }

    if (item.referenceId) {
      setIsOpen(false);
      const role = user?.role ? user.role.toUpperCase() : 'STUDENT';
      let targetPath = `/student/complaints/${item.referenceId}`;
      if (role === 'STAFF') {
        targetPath = `/staff/complaints/${item.referenceId}`;
      } else if (role === 'ADMIN') {
        targetPath = `/admin/complaints/${item.referenceId}`;
      }
      navigate(targetPath);
    }
  };

  return (
    <div style={{ position: 'relative' }} ref={dropdownRef}>
      <div
        onClick={() => setIsOpen(!isOpen)}
        style={{ position: 'relative', cursor: 'pointer', padding: '6px' }}
        title="Notifications"
      >
        <Bell size={20} style={{ color: 'var(--text-muted)' }} />
        {unreadCount > 0 && (
          <span style={{
            position: 'absolute',
            top: '2px',
            right: '2px',
            backgroundColor: 'var(--accent-rose, #ef4444)',
            color: 'white',
            borderRadius: '50%',
            fontSize: '0.65rem',
            width: '16px',
            height: '16px',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            fontWeight: 'bold'
          }}>
            {unreadCount > 99 ? '99+' : unreadCount}
          </span>
        )}
      </div>

      {isOpen && (
        <div style={{
          position: 'absolute',
          right: 0,
          top: '35px',
          width: '320px',
          maxHeight: '400px',
          backgroundColor: '#ffffff',
          borderRadius: '10px',
          boxShadow: '0 10px 25px rgba(0,0,0,0.15)',
          border: '1px solid #e2e8f0',
          zIndex: 1000,
          overflow: 'hidden',
          display: 'flex',
          flexDirection: 'column'
        }}>
          <div style={{
            padding: '12px 16px',
            borderBottom: '1px solid #e2e8f0',
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            backgroundColor: '#f8fafc'
          }}>
            <span style={{ fontWeight: 700, fontSize: '0.9rem', color: '#1e293b' }}>
              Notifications ({unreadCount} unread)
            </span>
            {unreadCount > 0 && (
              <button
                onClick={handleMarkAllAsRead}
                style={{
                  background: 'none',
                  border: 'none',
                  color: '#4f46e5',
                  fontSize: '0.75rem',
                  fontWeight: 600,
                  cursor: 'pointer',
                  display: 'flex',
                  alignItems: 'center',
                  gap: '4px'
                }}
              >
                <CheckCheck size={14} /> Mark all read
              </button>
            )}
          </div>

          <div style={{ overflowY: 'auto', flex: 1, maxHeight: '320px' }}>
            {notifications.length === 0 ? (
              <div style={{ padding: '24px', textAlign: 'center', color: '#64748b', fontSize: '0.85rem' }}>
                No notifications found
              </div>
            ) : (
              notifications.map((item) => {
                const isItemRead = item.isRead ?? item.read ?? false;
                return (
                  <div
                    key={item.id}
                    onClick={(e) => handleNotificationClick(item, e)}
                    style={{
                      padding: '12px 16px',
                      borderBottom: '1px solid #f1f5f9',
                      backgroundColor: isItemRead ? '#ffffff' : '#f0f9ff',
                      display: 'flex',
                      flexDirection: 'column',
                      gap: '4px',
                      position: 'relative',
                      cursor: item.referenceId ? 'pointer' : 'default',
                      transition: 'background-color 0.15s ease'
                    }}
                  >
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                      <span style={{ fontWeight: isItemRead ? 600 : 700, fontSize: '0.825rem', color: '#0f172a' }}>
                        {item.title}
                      </span>
                      {!isItemRead && (
                        <button
                          onClick={(e) => handleMarkAsRead(item.id, e)}
                          title="Mark as read"
                          style={{ background: 'none', border: 'none', cursor: 'pointer', color: '#3b82f6' }}
                        >
                          <Circle size={10} fill="#3b82f6" />
                        </button>
                      )}
                    </div>
                    <p style={{ margin: 0, fontSize: '0.775rem', color: '#475569', lineHeight: 1.3 }}>
                      {item.message}
                    </p>
                    <span style={{ fontSize: '0.675rem', color: '#94a3b8', marginTop: '4px' }}>
                      {item.createdAt ? new Date(item.createdAt).toLocaleString() : ''}
                    </span>
                  </div>
                );
              })
            )}
          </div>
        </div>
      )}
    </div>
  );
};

export default NotificationBell;
