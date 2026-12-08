import React from 'react';
import { Routes, Route, Navigate, BrowserRouter } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { NotificationProvider } from './context/NotificationContext';
import Navbar from './components/common/Navbar';
import Sidebar from './components/common/Sidebar';

import LoginPage from './pages/auth/LoginPage';
import RegisterPage from './pages/auth/RegisterPage';
import VerifyEmailPage from './pages/auth/VerifyEmailPage';
import ForgotPasswordPage from './pages/auth/ForgotPasswordPage';
import VerifyResetOtpPage from './pages/auth/VerifyResetOtpPage';
import SetNewPasswordPage from './pages/auth/SetNewPasswordPage';

import StudentDashboard from './pages/student/StudentDashboard';
import CreateComplaintPage from './pages/student/CreateComplaintPage';
import MyComplaintsPage from './pages/student/MyComplaintsPage';
import ComplaintDetailPage from './pages/student/ComplaintDetailPage';

import StaffDashboard from './pages/staff/StaffDashboard';

import AdminDashboard from './pages/admin/AdminDashboard';
import AllComplaintsPage from './pages/admin/AllComplaintsPage';
import EscalatedComplaintsPage from './pages/admin/EscalatedComplaintsPage';
import DepartmentManagementPage from './pages/admin/DepartmentManagementPage';
import FacultyDirectoryPage from './pages/admin/FacultyDirectoryPage';
import UserManagementPage from './pages/admin/UserManagementPage';

const ProtectedRoute = ({ allowedRoles, children }) => {
  const { user, loading } = useAuth();

  if (loading) {
    return (
      <div className="loading-spinner">
        <div className="spinner"></div>
        <p>Verifying authentication...</p>
      </div>
    );
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    // Redirect authorized role to their default dashboard
    if (user.role === 'STUDENT') return <Navigate to="/student/dashboard" replace />;
    if (user.role === 'STAFF') return <Navigate to="/staff/dashboard" replace />;
    if (user.role === 'ADMIN') return <Navigate to="/admin/dashboard" replace />;
    return <Navigate to="/login" replace />;
  }

  return children;
};

const Layout = ({ children }) => {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <Navbar />
      <div className="app-container">
        <Sidebar />
        <main className="main-content">{children}</main>
      </div>
    </div>
  );
};

const DefaultRedirect = () => {
  const { user, loading } = useAuth();
  if (loading) return null;
  if (!user) return <Navigate to="/login" replace />;
  if (user.role === 'STUDENT') return <Navigate to="/student/dashboard" replace />;
  if (user.role === 'STAFF') return <Navigate to="/staff/dashboard" replace />;
  if (user.role === 'ADMIN') return <Navigate to="/admin/dashboard" replace />;
  return <Navigate to="/login" replace />;
};

function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/verify-email" element={<VerifyEmailPage />} />
      <Route path="/forgot-password" element={<ForgotPasswordPage />} />
      <Route path="/reset-password/verify-otp" element={<VerifyResetOtpPage />} />
      <Route path="/reset-password/new-password" element={<SetNewPasswordPage />} />

      {/* Student Routes */}
      <Route path="/student/dashboard" element={<ProtectedRoute allowedRoles={['STUDENT']}><Layout><StudentDashboard /></Layout></ProtectedRoute>} />
      <Route path="/student/create-complaint" element={<ProtectedRoute allowedRoles={['STUDENT']}><Layout><CreateComplaintPage /></Layout></ProtectedRoute>} />
      <Route path="/student/my-complaints" element={<ProtectedRoute allowedRoles={['STUDENT']}><Layout><MyComplaintsPage /></Layout></ProtectedRoute>} />
      <Route path="/student/complaints/:id" element={<ProtectedRoute allowedRoles={['STUDENT', 'STAFF', 'ADMIN']}><Layout><ComplaintDetailPage /></Layout></ProtectedRoute>} />

      {/* Staff Routes */}
      <Route path="/staff/dashboard" element={<ProtectedRoute allowedRoles={['STAFF', 'ADMIN']}><Layout><StaffDashboard /></Layout></ProtectedRoute>} />
      <Route path="/staff/complaints/:id" element={<ProtectedRoute allowedRoles={['STAFF', 'ADMIN']}><Layout><ComplaintDetailPage /></Layout></ProtectedRoute>} />

      {/* Admin Routes */}
      <Route path="/admin/dashboard" element={<ProtectedRoute allowedRoles={['ADMIN']}><Layout><AdminDashboard /></Layout></ProtectedRoute>} />
      <Route path="/admin/all-complaints" element={<ProtectedRoute allowedRoles={['ADMIN']}><Layout><AllComplaintsPage /></Layout></ProtectedRoute>} />
      <Route path="/admin/complaints/:id" element={<ProtectedRoute allowedRoles={['ADMIN']}><Layout><ComplaintDetailPage /></Layout></ProtectedRoute>} />
      <Route path="/admin/escalated-complaints" element={<ProtectedRoute allowedRoles={['ADMIN']}><Layout><EscalatedComplaintsPage /></Layout></ProtectedRoute>} />
      <Route path="/admin/departments" element={<ProtectedRoute allowedRoles={['ADMIN']}><Layout><DepartmentManagementPage /></Layout></ProtectedRoute>} />
      <Route path="/admin/faculty" element={<ProtectedRoute allowedRoles={['ADMIN']}><Layout><FacultyDirectoryPage /></Layout></ProtectedRoute>} />
      <Route path="/admin/users" element={<ProtectedRoute allowedRoles={['ADMIN']}><Layout><UserManagementPage /></Layout></ProtectedRoute>} />


      <Route path="/" element={<DefaultRedirect />} />
      <Route path="*" element={<DefaultRedirect />} />
    </Routes>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <NotificationProvider>
        <AuthProvider>
          <AppRoutes />
        </AuthProvider>
      </NotificationProvider>
    </BrowserRouter>
  );
}
