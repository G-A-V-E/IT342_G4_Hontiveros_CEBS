import React from 'react';

/**
 * VerificationBadge Component
 * Displays the email verification status of a user.
 * Can be used in user profiles, navigation bars, or anywhere verification status needs to be shown.
 */
const VerificationBadge = ({ isVerified, showTooltip = true, size = 'sm' }) => {
  // Size variants: 'sm', 'md', 'lg'
  const sizeClasses = {
    sm: { icon: 16, text: 'small' },
    md: { icon: 20, text: 'normal' },
    lg: { icon: 24, text: 'large' }
  };

  const { icon, text } = sizeClasses[size] || sizeClasses.sm;

  if (isVerified) {
    return (
      <span 
        className="badge bg-success d-inline-flex align-items-center gap-1"
        title={showTooltip ? "Email verified" : undefined}
      >
        <svg width={icon} height={icon} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
          <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
          <polyline points="22 4 12 14.01 9 11.01"/>
        </svg>
        <span style={{ fontSize: text === 'small' ? '0.75rem' : text === 'large' ? '1rem' : '0.875rem' }}>
          Verified
        </span>
      </span>
    );
  }

  return (
    <span 
      className="badge bg-warning text-dark d-inline-flex align-items-center gap-1"
      title={showTooltip ? "Email not verified" : undefined}
    >
      <svg width={icon} height={icon} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
        <circle cx="12" cy="12" r="10"/>
        <line x1="12" y1="8" x2="12" y2="12"/>
        <line x1="12" y1="16" x2="12.01" y2="16"/>
      </svg>
      <span style={{ fontSize: text === 'small' ? '0.75rem' : text === 'large' ? '1rem' : '0.875rem' }}>
        Not Verified
      </span>
    </span>
  );
};

/**
 * VerificationAlert Component
 * Displays a prominent alert for unverified users with action buttons.
 */
export const VerificationAlert = ({ userEmail, onResend, isResending }) => {
  return (
    <div className="alert alert-warning alert-dismissible fade show" role="alert">
      <div className="d-flex align-items-center gap-2">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
          <circle cx="12" cy="12" r="10"/>
          <line x1="12" y1="8" x2="12" y2="12"/>
          <line x1="12" y1="16" x2="12.01" y2="16"/>
        </svg>
        <div>
          <strong>Email Not Verified</strong>
          <p className="mb-0 small">
            Please verify your email address ({userEmail}) to access all features.
            Check your inbox and spam folder.
          </p>
        </div>
      </div>
      <div className="mt-2">
        <button 
          className="btn btn-sm btn-outline-warning me-2"
          onClick={onResend}
          disabled={isResending}
        >
          {isResending ? 'Sending...' : 'Resend Verification Email'}
        </button>
        <a href="/verify-email" className="btn btn-sm btn-warning">
          Verify Now
        </a>
      </div>
      <button 
        type="button" 
        className="btn-close" 
        data-bs-dismiss="alert" 
        aria-label="Close"
      ></button>
    </div>
  );
};

export default VerificationBadge;