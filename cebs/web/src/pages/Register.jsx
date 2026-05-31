import { useEffect, useRef, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { normalizeApiError } from '../services/api';

export default function Register() {
  const navigate = useNavigate();
  const timeoutRef = useRef(null);
  const { register, authReady, isAuthenticated, authError, clearAuthError } = useAuth();

  const [form, setForm] = useState({
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    confirmPassword: '',
  });
  const [errors, setErrors] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [localError, setLocalError] = useState('');
  const [successMessage, setSuccessMessage] = useState('');

  useEffect(() => {
    clearAuthError();
  }, [clearAuthError]);

  useEffect(() => {
    if (authReady && isAuthenticated) {
      navigate('/my-requests', { replace: true });
    }

    return () => {
      if (timeoutRef.current) {
        window.clearTimeout(timeoutRef.current);
      }
    };
  }, [authReady, isAuthenticated, navigate]);

  const validate = () => {
    const nextErrors = {};
    const firstName = form.firstName.trim();
    const lastName = form.lastName.trim();
    const email = form.email.trim();
    const password = form.password;
    const confirmPassword = form.confirmPassword;

    if (!firstName) nextErrors.firstName = 'First name is required.';
    if (!lastName) nextErrors.lastName = 'Last name is required.';

    if (!email) {
      nextErrors.email = 'Email is required.';
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      nextErrors.email = 'Enter a valid email address.';
    }

    if (!password) {
      nextErrors.password = 'Password is required.';
    } else if (password.length < 8) {
      nextErrors.password = 'Password must be at least 8 characters.';
    }

    if (!confirmPassword) {
      nextErrors.confirmPassword = 'Please confirm your password.';
    } else if (password !== confirmPassword) {
      nextErrors.confirmPassword = 'Passwords do not match.';
    }

    setErrors(nextErrors);
    return Object.keys(nextErrors).length === 0;
  };

  const handleChange = (event) => {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: '' }));
    setLocalError('');
    setSuccessMessage('');
  };

  const handleSubmit = async (event) => {
    event.preventDefault();

    if (!validate()) {
      return;
    }

    setSubmitting(true);
    setLocalError('');
    setSuccessMessage('');

    try {
      await register({
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim(),
        email: form.email.trim(),
        password: form.password,
      });

      setSuccessMessage('Registration completed successfully. Redirecting to login...');

      timeoutRef.current = window.setTimeout(() => {
        navigate('/login', { replace: true });
      }, 900);
    } catch (error) {
      setLocalError(normalizeApiError(error));
    } finally {
      setSubmitting(false);
    }
  };

  if (!authReady) {
    return (
      <div className="container py-5">
        <div className="d-flex justify-content-center align-items-center" style={{ minHeight: '50vh' }}>
          <div className="spinner-border" role="status" aria-label="Loading" />
        </div>
      </div>
    );
  }

  return (
    <div className="row justify-content-center">
      <div className="col-12 col-md-10 col-lg-7">
        <div className="card border-4 border-dark shadow-lg">
          <div className="card-header bg-warning text-dark border-bottom border-4 border-dark">
            <h1 className="h4 mb-0 text-uppercase fw-bold">Register</h1>
          </div>

          <div className="card-body bg-light">
            {(localError || authError) && (
              <div className="alert alert-danger border-2 border-dark text-uppercase fw-semibold">
                {localError || authError}
              </div>
            )}

            {successMessage && (
              <div className="alert alert-success border-2 border-dark text-uppercase fw-semibold">
                {successMessage}
              </div>
            )}

            <form onSubmit={handleSubmit} noValidate>
              <div className="row">
                <div className="col-12 col-md-6 mb-3">
                  <label className="form-label text-uppercase fw-semibold" htmlFor="register-first-name">
                    First Name
                  </label>
                  <input
                    id="register-first-name"
                    name="firstName"
                    type="text"
                    className={`form-control border-3 border-dark ${errors.firstName ? 'is-invalid' : ''}`}
                    value={form.firstName}
                    onChange={handleChange}
                    autoComplete="given-name"
                  />
                  {errors.firstName && <div className="invalid-feedback">{errors.firstName}</div>}
                </div>

                <div className="col-12 col-md-6 mb-3">
                  <label className="form-label text-uppercase fw-semibold" htmlFor="register-last-name">
                    Last Name
                  </label>
                  <input
                    id="register-last-name"
                    name="lastName"
                    type="text"
                    className={`form-control border-3 border-dark ${errors.lastName ? 'is-invalid' : ''}`}
                    value={form.lastName}
                    onChange={handleChange}
                    autoComplete="family-name"
                  />
                  {errors.lastName && <div className="invalid-feedback">{errors.lastName}</div>}
                </div>
              </div>

              <div className="mb-3">
                <label className="form-label text-uppercase fw-semibold" htmlFor="register-email">
                  Email
                </label>
                <input
                  id="register-email"
                  name="email"
                  type="email"
                  className={`form-control border-3 border-dark ${errors.email ? 'is-invalid' : ''}`}
                  value={form.email}
                  onChange={handleChange}
                  autoComplete="email"
                />
                {errors.email && <div className="invalid-feedback">{errors.email}</div>}
              </div>

              <div className="row">
                <div className="col-12 col-md-6 mb-3">
                  <label className="form-label text-uppercase fw-semibold" htmlFor="register-password">
                    Password
                  </label>
                  <input
                    id="register-password"
                    name="password"
                    type="password"
                    className={`form-control border-3 border-dark ${errors.password ? 'is-invalid' : ''}`}
                    value={form.password}
                    onChange={handleChange}
                    autoComplete="new-password"
                  />
                  {errors.password && <div className="invalid-feedback">{errors.password}</div>}
                </div>

                <div className="col-12 col-md-6 mb-3">
                  <label className="form-label text-uppercase fw-semibold" htmlFor="register-confirm-password">
                    Confirm Password
                  </label>
                  <input
                    id="register-confirm-password"
                    name="confirmPassword"
                    type="password"
                    className={`form-control border-3 border-dark ${errors.confirmPassword ? 'is-invalid' : ''}`}
                    value={form.confirmPassword}
                    onChange={handleChange}
                    autoComplete="new-password"
                  />
                  {errors.confirmPassword && <div className="invalid-feedback">{errors.confirmPassword}</div>}
                </div>
              </div>

              <button type="submit" className="btn btn-dark w-100 text-uppercase fw-bold" disabled={submitting}>
                {submitting ? 'Creating account...' : 'Create Account'}
              </button>
            </form>
          </div>

          <div className="card-footer bg-white border-top border-4 border-dark text-center">
            <span className="small text-uppercase fw-semibold me-1">Already registered?</span>
            <Link to="/login" className="text-dark fw-bold text-uppercase">
              Login
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
}