import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { resendVerification } from '../services/api';
import { toast } from 'react-toastify';

const Register = () => {
  const [form, setForm] = useState({ firstName: '', lastName: '', email: '', password: '' });
  const { register, user } = useAuth();
  const navigate = useNavigate();
  const [showVerificationMessage, setShowVerificationMessage] = useState(false);
  const [resendEmail, setResendEmail] = useState('');
  const [resending, setResending] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    const success = await register(form);
    if (success) {
      setShowVerificationMessage(true);
      setForm({ firstName: '', lastName: '', email: '', password: '' });
    }
  };

  const handleResend = async (e) => {
    e.preventDefault();
    const email = resendEmail || user?.email || form.email;
    if (!email) {
      toast.error('Please enter your email address');
      return;
    }

    setResending(true);
    try {
      await resendVerification(email);
      toast.success('Verification email sent! Please check your inbox.');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to resend verification email');
    } finally {
      setResending(false);
    }
  };

  if (showVerificationMessage && user) {
    return (
      <div className="page-container">
        <div className="row justify-content-center">
          <div className="col-12 col-lg-6">
            <div className="page-card">
              <span className="brand-badge mb-3">Registration Successful</span>
              <div className="text-center">
                <div className="mb-4">
                  <svg width="80" height="80" viewBox="0 0 24 24" fill="none" stroke="#28a745" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                    <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
                    <polyline points="22 4 12 14.01 9 11.01"/>
                  </svg>
                </div>
                <h1 className="h3 fw-bold mb-3">Check Your Email</h1>
                <p className="text-muted mb-4">
                  We've sent a verification link to <strong>{user.email}</strong>. 
                  Please click the link in the email to verify your account.
                </p>
                <div className="alert alert-info" role="alert">
                  <small>
                    Didn't receive the email? Check your spam folder or use the form below to resend.
                  </small>
                </div>
                
                <form onSubmit={handleResend} className="row g-2 justify-content-center mb-3">
                  <div className="col-auto">
                    <input
                      type="email"
                      className="form-control"
                      placeholder="Enter your email"
                      value={resendEmail}
                      onChange={(e) => setResendEmail(e.target.value)}
                      disabled={resending}
                    />
                  </div>
                  <div className="col-auto">
                    <button 
                      type="submit" 
                      className="btn btn-outline-primary"
                      disabled={resending}
                    >
                      {resending ? 'Sending...' : 'Resend Email'}
                    </button>
                  </div>
                </form>

                <div className="d-grid gap-2">
                  <Link to="/login" className="btn btn-primary btn-lg">
                    Go to Login
                  </Link>
                  <button 
                    className="btn btn-outline-secondary"
                    onClick={() => {
                      setShowVerificationMessage(false);
                      navigate('/');
                    }}
                  >
                    Continue to Dashboard
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="page-container">
      <div className="row justify-content-center">
        <div className="col-12 col-lg-6">
          <div className="page-card">
            <span className="brand-badge mb-3">Create your account</span>
            <h1 className="h2 fw-black mb-2">Register for CEBS</h1>
            <p className="section-subtitle mb-4">
              Sign up to request equipment, track approvals, and manage your borrowing history.
            </p>

            <form onSubmit={handleSubmit}>
              <div className="row g-3">
                <div className="col-md-6">
                  <label className="form-label">First Name</label>
                  <input
                    type="text"
                    className="form-control"
                    placeholder="Juan"
                    value={form.firstName}
                    onChange={(e) => setForm({ ...form, firstName: e.target.value })}
                    required
                  />
                </div>

                <div className="col-md-6">
                  <label className="form-label">Last Name</label>
                  <input
                    type="text"
                    className="form-control"
                    placeholder="Dela Cruz"
                    value={form.lastName}
                    onChange={(e) => setForm({ ...form, lastName: e.target.value })}
                    required
                  />
                </div>

                <div className="col-12">
                  <label className="form-label">Email</label>
                  <input
                    type="email"
                    className="form-control"
                    placeholder="name@school.edu"
                    value={form.email}
                    onChange={(e) => setForm({ ...form, email: e.target.value })}
                    required
                  />
                </div>

                <div className="col-12">
                  <label className="form-label">Password</label>
                  <input
                    type="password"
                    className="form-control"
                    placeholder="Create a strong password"
                    value={form.password}
                    onChange={(e) => setForm({ ...form, password: e.target.value })}
                    required
                  />
                  <div className="form-text">
                    Must be at least 8 characters with at least one letter and one number.
                  </div>
                </div>
              </div>

              <button type="submit" className="btn btn-primary w-100 btn-lg mt-4">
                Register
              </button>
            </form>

            <p className="text-center mt-4 mb-0">
              Already have an account? <Link to="/login">Sign in</Link>
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Register;