import React, { useState, useEffect } from 'react';
import { useNavigate, useLocation, Link } from 'react-router-dom';
import { useNotification } from '../../context/NotificationContext';
import authService from '../../services/authService';
import { ShieldCheck, RotateCw, ArrowLeft, CheckCircle2 } from 'lucide-react';

const VerifyResetOtpPage = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const { addToast } = useNotification();

  const initialEmail = location.state?.email || '';
  const [email, setEmail] = useState(initialEmail);
  const [otp, setOtp] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [resending, setResending] = useState(false);
  const [cooldown, setCooldown] = useState(60);
  const [errorMessage, setErrorMessage] = useState('');

  // 60-second cooldown timer
  useEffect(() => {
    let timer;
    if (cooldown > 0) {
      timer = setInterval(() => {
        setCooldown((prev) => prev - 1);
      }, 1000);
    }
    return () => clearInterval(timer);
  }, [cooldown]);

  const maskEmail = (str) => {
    if (!str || !str.includes('@')) return str;
    const parts = str.split('@');
    const name = parts[0];
    const domain = parts[1];
    if (name.length <= 2) return name[0] + '***@' + domain;
    return name[0] + '***' + name[name.length - 1] + '@' + domain;
  };

  const handleVerify = async (e) => {
    e.preventDefault();
    if (otp.length !== 6) {
      setErrorMessage('Please enter the 6-digit verification code.');
      return;
    }
    setErrorMessage('');
    setSubmitting(true);
    try {
      const res = await authService.verifyResetOtp(email.trim().toLowerCase(), otp.trim());
      addToast('Verification code accepted. Please set your new password.', 'success');
      // Pass single-use reset authorization token to the next step
      navigate('/reset-password/new-password', {
        state: {
          email: email.trim().toLowerCase(),
          resetToken: res.data.resetToken
        }
      });
    } catch (err) {
      const msg = err.response?.data?.message || 'Verification failed. Please check the code.';
      setErrorMessage(msg);
      addToast(msg, 'error');
    } finally {
      setSubmitting(false);
    }
  };

  const handleResend = async () => {
    if (cooldown > 0 || resending) return;
    if (!email) {
      setErrorMessage('Email address is required to resend verification code.');
      return;
    }
    setErrorMessage('');
    setResending(true);
    try {
      const res = await authService.resendResetOtp(email.trim().toLowerCase());
      addToast(res.message || 'If an eligible account exists, a new code has been sent.', 'info');
      setCooldown(60);
      setOtp('');
    } catch (err) {
      const msg = err.response?.data?.message || 'Failed to resend code. Please try again.';
      setErrorMessage(msg);
      addToast(msg, 'error');
    } finally {
      setResending(false);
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
            <ShieldCheck size={32} />
          </div>
          <h1>Verify Reset Code</h1>
          <p className="subtitle" style={{ marginTop: '0.25rem' }}>
            Enter the 6-digit verification code sent to
          </p>
          <div style={{
            display: 'inline-block',
            fontWeight: 600,
            color: 'var(--text-main)',
            backgroundColor: 'var(--bg-primary)',
            padding: '0.35rem 0.75rem',
            borderRadius: '20px',
            fontSize: '0.9rem',
            marginTop: '0.35rem'
          }}>
            {maskEmail(email) || 'your campus email'}
          </div>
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

        <form onSubmit={handleVerify}>
          {!initialEmail && (
            <div className="form-group">
              <label className="form-label">Campus Email Address</label>
              <input
                type="email"
                className="form-control"
                placeholder="user@campus.edu"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>
          )}

          <div className="form-group">
            <label className="form-label" style={{ textAlign: 'center', display: 'block' }}>
              6-Digit Reset Code
            </label>
            <input
              type="text"
              inputMode="numeric"
              maxLength={6}
              className="form-control"
              placeholder="000000"
              style={{
                textAlign: 'center',
                letterSpacing: '8px',
                fontSize: '1.75rem',
                fontWeight: 700,
                padding: '0.6rem 0.5rem'
              }}
              value={otp}
              onChange={(e) => setOtp(e.target.value.replace(/\D/g, ''))}
              required
              autoFocus
            />
            <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', textAlign: 'center', marginTop: '0.5rem' }}>
              Code is valid for 5 minutes • Max 5 attempts
            </div>
          </div>

          <button
            type="submit"
            className="btn btn-primary"
            style={{ width: '100%', marginTop: '0.75rem' }}
            disabled={submitting || otp.length !== 6}
          >
            <CheckCircle2 size={18} />
            <span>{submitting ? 'Verifying...' : 'Verify Code'}</span>
          </button>
        </form>

        <div style={{ marginTop: '1.5rem', textAlign: 'center', borderTop: '1px solid var(--border-color)', paddingTop: '1.25rem' }}>
          <p style={{ fontSize: '0.875rem', color: 'var(--text-muted)', marginBottom: '0.75rem' }}>
            Didn't receive the verification email?
          </p>
          <button
            type="button"
            className="btn btn-secondary btn-sm"
            onClick={handleResend}
            disabled={cooldown > 0 || resending}
            style={{ minWidth: '150px' }}
          >
            <RotateCw size={14} className={resending ? 'spin' : ''} />
            <span>{cooldown > 0 ? `Resend Code in ${cooldown}s` : (resending ? 'Sending...' : 'Resend Code')}</span>
          </button>
        </div>

        <div style={{ textAlign: 'center', marginTop: '1.5rem', fontSize: '0.9rem' }}>
          <Link to="/login" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem', color: 'var(--text-muted)' }}>
            <ArrowLeft size={16} />
            <span>Back to Sign In</span>
          </Link>
        </div>
      </div>
    </div>
  );
};

export default VerifyResetOtpPage;
