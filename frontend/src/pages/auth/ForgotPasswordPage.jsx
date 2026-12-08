import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useNotification } from '../../context/NotificationContext';
import authService from '../../services/authService';
import { KeyRound, Send, ArrowLeft, ShieldAlert } from 'lucide-react';

const ForgotPasswordPage = () => {
  const [email, setEmail] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');

  const navigate = useNavigate();
  const { addToast } = useNotification();

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!email) return;

    setErrorMessage('');
    setSubmitting(true);
    try {
      const normalizedEmail = email.trim().toLowerCase();
      const res = await authService.forgotPassword(normalizedEmail);
      addToast(res.message || 'If an eligible account exists, a verification code has been sent.', 'info');
      // Navigate to Reset OTP Verification Page with email in navigation state
      navigate('/reset-password/verify-otp', { state: { email: normalizedEmail } });
    } catch (err) {
      const msg = err.response?.data?.message || 'Unable to process request. Please try again.';
      setErrorMessage(msg);
      addToast(msg, 'error');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div style={{
      minHeight: '100vh',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      backgroundColor: 'var(--bg-primary)',
      padding: '1.5rem'
    }}>
      <div className="card" style={{ width: '100%', maxWidth: '440px', padding: '2.5rem 2rem' }}>
        <div style={{ textAlign: 'center', marginBottom: '2rem' }}>
          <div style={{
            display: 'inline-flex',
            alignItems: 'center',
            justifyContent: 'center',
            width: '60px',
            height: '60px',
            borderRadius: '50%',
            backgroundColor: 'var(--primary-light)',
            color: 'var(--primary)',
            marginBottom: '1rem'
          }}>
            <KeyRound size={32} />
          </div>
          <h1>Forgot Password</h1>
          <p className="subtitle" style={{ marginTop: '0.25rem' }}>
            Enter your registered campus email to receive a password reset code.
          </p>
        </div>

        {errorMessage && (
          <div style={{
            backgroundColor: 'rgba(239, 68, 68, 0.1)',
            border: '1px solid rgba(239, 68, 68, 0.3)',
            color: '#dc2626',
            borderRadius: '6px',
            padding: '0.75rem 1rem',
            marginBottom: '1.25rem',
            fontSize: '0.875rem',
            textAlign: 'center'
          }}>
            {errorMessage}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Registered Campus Email Address</label>
            <input
              type="email"
              className="form-control"
              placeholder="user@campus.edu"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              autoFocus
            />
          </div>

          <button
            type="submit"
            className="btn btn-primary"
            style={{ width: '100%', marginTop: '0.5rem' }}
            disabled={submitting || !email}
          >
            <Send size={18} />
            <span>{submitting ? 'Sending Code...' : 'Send Verification Code'}</span>
          </button>
        </form>

        <div style={{
          marginTop: '1.5rem',
          padding: '0.85rem 1rem',
          backgroundColor: 'var(--bg-primary)',
          borderRadius: '6px',
          fontSize: '0.8rem',
          color: 'var(--text-muted)',
          display: 'flex',
          gap: '0.5rem',
          alignItems: 'flex-start'
        }}>
          <ShieldAlert size={16} style={{ flexShrink: 0, marginTop: '2px', color: 'var(--primary)' }} />
          <span>
            Works for Student, Staff, and Admin accounts. Deactivated accounts will not receive reset codes.
          </span>
        </div>

        <div style={{ textAlign: 'center', marginTop: '1.75rem', fontSize: '0.9rem' }}>
          <Link to="/login" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem', color: 'var(--text-muted)' }}>
            <ArrowLeft size={16} />
            <span>Back to Sign In</span>
          </Link>
        </div>
      </div>
    </div>
  );
};

export default ForgotPasswordPage;
