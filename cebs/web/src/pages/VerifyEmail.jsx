import React, { useEffect, useState } from 'react';
import { useSearchParams, Link, useNavigate } from 'react-router-dom';
import { verifyEmail, resendVerification } from '../services/api';
import { toast } from 'react-toastify';

/**
 * VerifyEmail Component
 * Handles email verification when user clicks the link in their email.
 * Also provides options to resend verification email if needed.
 */
const VerifyEmail = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const token = searchParams.get('token');
  
  // Status: 'verifying', 'success', 'error', 'no-token'
  const [status, setStatus] = useState('verifying');
  const [message, setMessage] = useState('');
  const [detailedError, setDetailedError] = useState('');
  
  // Resend form state
  const [resendEmail, setResendEmail] = useState('');
  const [resending, setResending] = useState(false);
  const [resendSuccess, setResendSuccess] = useState(false);

  useEffect(() => {
    // Check if token exists
    if (!token) {
      setStatus('no-token');
      setMessage('No verification token provided');
      setDetailedError('The verification link you clicked is incomplete. Please request a new verification email.');
      return;
    }

    // Validate token format (basic check)
    if (token.length < 10) {
      setStatus('error');
      setMessage('Invalid verification token');
      setDetailedError('The verification token format is invalid. Please request a new verification email.');
      return;
    }

    const verifyToken = async () => {
      try {
        const response = await verifyEmail(token);
        setStatus('success');
        setMessage('Your email has been verified successfully!');
        toast.success('Email verified successfully! You can now log in.');
      } catch (err) {
        setStatus('error');
        const errorMsg = err.response?.data?.message || 'Failed to verify email';
        setMessage('Verification Failed');
        
        // Provide more specific error messages
        if (errorMsg.includes('expired')) {
          setDetailedError('This verification link has expired. Verification links are valid for 24 hours. Please request a new one.');
        } else if (errorMsg.includes('already been used') || errorMsg.includes('already verified')) {
          setDetailedError('This verification link has already been used. Your email may already be verified. Try logging in instead.');
        } else if (errorMsg.includes('not found') || errorMsg.includes('Invalid token')) {
          setDetailedError('The verification token is invalid. This could happen if the link was copied incorrectly or has been tampered with.');
        } else {
          setDetailedError(errorMsg);
        }
        
        toast.error(errorMsg);
      }
    };

    verifyToken();
  }, [token]);

  const handleResend = async (e) => {
    e.preventDefault();
    
    // Basic email validation
    if (!resendEmail) {
      toast.error('Please enter your email address');
      return;
    }
    
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(resendEmail)) {
      toast.error('Please enter a valid email address');
      return;
    }

    setResending(true);
    setResendSuccess(false);
    
    try {
      await resendVerification(resendEmail);
      setResendSuccess(true);
      toast.success('Verification email sent! Please check your inbox and spam folder.');
      setResendEmail('');
    } catch (err) {
      const errorMsg = err.response?.data?.message || 'Failed to resend verification email';
      toast.error(errorMsg);
      
      // Provide more specific guidance
      if (errorMsg.includes('cooldown') || errorMsg.includes('wait')) {
        toast.info('Please wait a moment before requesting another email.');
      } else if (errorMsg.includes('limit')) {
        toast.info('You have reached the daily limit. Please try again tomorrow.');
      }
    } finally {
      setResending(false);
    }
  };

  // Loading state
  if (status === 'verifying') {
    return (
      <div className="page-container">
        <div className="row justify-content-center">
          <div className="col-12 col-lg-6">
            <div className="page-card text-center">
              <div className="mb-4">
                <div className="spinner-border text-primary" role="status" style={{ width: '3rem', height: '3rem' }}>
                  <span className="visually-hidden">Loading...</span>
                </div>
              </div>
              <h2 className="h4 fw-bold mb-3">Verifying Your Email</h2>
              <p className="text-muted">Please wait while we verify your email address...</p>
              <div className="mt-3">
                <small className="text-muted">This should only take a moment</small>
              </div>
            </div>
          </div>
        </div>
      </div>
    );
  }

  // Success state
  if (status === 'success') {
    return (
      <div className="page-container">
        <div className="row justify-content-center">
          <div className="col-12 col-lg-6">
            <div className="page-card text-center">
              <div className="mb-4">
                <svg width="80" height="80" viewBox="0 0 24 24" fill="none" stroke="#28a745" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
                  <polyline points="22 4 12 14.01 9 11.01"/>
                </svg>
              </div>
              <h2 className="h3 fw-bold mb-3 text-success">Email Verified!</h2>
              <p className="text-muted mb-4">{message}</p>
              <div className="alert alert-success" role="alert">
                <small>
                  <strong>What's next?</strong>
                  <ul className="mb-0 mt-2">
                    <li>Log in to your account</li>
                    <li>Browse available equipment</li>
                    <li>Submit borrowing requests</li>
                  </ul>
                </small>
              </div>
              <div className="d-grid gap-2">
                <Link to="/login" className="btn btn-primary btn-lg">
                  Go to Login
                </Link>
                <button 
                  className="btn btn-outline-secondary"
                  onClick={() => navigate('/')}
                >
                  Return to Home
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    );
  }

  // Error state (including no-token)
  return (
    <div className="page-container">
      <div className="row justify-content-center">
        <div className="col-12 col-lg-6">
          <div className="page-card text-center">
            <div className="mb-4">
              <svg width="80" height="80" viewBox="0 0 24 24" fill="none" stroke="#dc3545" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <circle cx="12" cy="12" r="10"/>
                <line x1="15" y1="9" x2="9" y2="15"/>
                <line x1="9" y1="9" x2="15" y2="15"/>
              </svg>
            </div>
            <h2 className="h3 fw-bold mb-3 text-danger">
              {status === 'no-token' ? 'Missing Verification Token' : 'Verification Failed'}
            </h2>
            <p className="text-muted mb-4">{message}</p>
            
            {detailedError && (
              <div className="alert alert-warning text-start" role="alert">
                <small>
                  <strong>Details:</strong>
                  <p className="mb-0 mt-2">{detailedError}</p>
                </small>
              </div>
            )}

            {resendSuccess && (
              <div className="alert alert-success text-start" role="alert">
                <small>
                  <strong>Check your email!</strong>
                  <p className="mb-0 mt-2">We've sent a new verification link to your email address. Please check your inbox and spam folder.</p>
                </small>
              </div>
            )}

            <div className="mt-4">
              <h5 className="h6 fw-bold mb-3">Request a New Verification Email</h5>
              <form onSubmit={handleResend} className="row g-2 justify-content-center">
                <div className="col-12 col-md-8">
                  <input
                    type="email"
                    className="form-control"
                    placeholder="Enter your email address"
                    value={resendEmail}
                    onChange={(e) => setResendEmail(e.target.value)}
                    disabled={resending}
                    aria-label="Email address for verification"
                  />
                </div>
                <div className="col-12 col-md-4">
                  <button 
                    type="submit" 
                    className="btn btn-primary w-100"
                    disabled={resending}
                  >
                    {resending ? (
                      <>
                        <span className="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>
                        Sending...
                      </>
                    ) : 'Resend Email'}
                  </button>
                </div>
              </form>
              <small className="text-muted">
                Make sure to check your spam folder if you don't see the email.
              </small>
            </div>

            <div className="mt-4">
              <Link to="/login" className="btn btn-outline-secondary me-2">
                Back to Login
              </Link>
              <button 
                className="btn btn-outline-primary"
                onClick={() => navigate('/register')}
              >
                Register New Account
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default VerifyEmail;
