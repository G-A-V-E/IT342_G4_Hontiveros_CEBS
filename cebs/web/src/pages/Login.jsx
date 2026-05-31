import { useEffect, useMemo, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { normalizeApiError } from '../services/api';

function normalizeRole(role) {
  if (!role) return '';
  return String(role).replace(/^ROLE_/, '').toUpperCase();
}

export default function Login() {
  const navigate = useNavigate();
  const location = useLocation();
  const { login, authReady, isAuthenticated, user, authError, clearAuthError } = useAuth();

  const [form, setForm] = useState({ email: '', password: '' });
  const [errors, setErrors] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [localError, setLocalError] = useState('');

  const redirectTo = useMemo(() => {
    const from = location.state?.from?.pathname;
    if (from) return from;
    return normalizeRole(user?.role) === 'ADMIN' ? '/manage-equipment' : '/my-requests';
  }, [location.state, user?.role]);

  useEffect(() => {
    clearAuthError();
  }, [clearAuthError]);

  useEffect(() => {
    if (authReady && isAuthenticated) {
      navigate(redirectTo, { replace: true });
    }
  }, [authReady, isAuthenticated, navigate, redirectTo]);

  const validate = () => {
    const nextErrors = {};
    const emailValue = form.email.trim();
    const passwordValue = form.password;

    if (!emailValue) {
      nextErrors.email = 'Email is required.';
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(emailValue)) {
      nextErrors.email = 'Enter a valid email address.';
    }

    if (!passwordValue) {
      nextErrors.password = 'Password is required.';
    }

    setErrors(nextErrors);
    return Object.keys(nextErrors).length === 0;
  };

  const handleChange = (event) => {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: '' }));
    setLocalError('');
  };

  const handleSubmit = async (event) => {
    event.preventDefault();

    if (!validate()) {
      return;
    }

    setSubmitting(true);
    setLocalError('');

    try {
      const session = await login({
        email: form.email.trim(),
        password: form.password,
      });

      const nextRole = normalizeRole(session?.user?.role || user?.role);

      navigate(nextRole === 'ADMIN' ? '/manage-equipment' : '/my-requests', { replace: true });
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
      <div className="col-12 col-md-8 col-lg-5">
        <div className="card border-4 border-dark shadow-lg">
          <div className="card-header bg-warning text-dark border-bottom border-4 border-dark">
            <h1 className="h4 mb-0 text-uppercase fw-bold">Login</h1>
          </div>

          <div className="card-body bg-light">
            {(localError || authError) && (
              <div className="alert alert-danger border-2 border-dark text-uppercase fw-semibold">
                {localError || authError}
              </div>
            )}

            <form onSubmit={handleSubmit} noValidate>
              <div className="mb-3">
                <label className="form-label text-uppercase fw-semibold" htmlFor="login-email">
                  Email
                </label>
                <input
                  id="login-email"
                  name="email"
                  type="email"
                  className={`form-control border-3 border-dark ${errors.email ? 'is-invalid' : ''}`}
                  value={form.email}
                  onChange={handleChange}
                  autoComplete="email"
                />
                {errors.email && <div className="invalid-feedback">{errors.email}</div>}
              </div>

              <div className="mb-3">
                <label className="form-label text-uppercase fw-semibold" htmlFor="login-password">
                  Password
                </label>
                <input
                  id="login-password"
                  name="password"
                  type="password"
                  className={`form-control border-3 border-dark ${errors.password ? 'is-invalid' : ''}`}
                  value={form.password}
                  onChange={handleChange}
                  autoComplete="current-password"
                />
                {errors.password && <div className="invalid-feedback">{errors.password}</div>}
              </div>

              <button type="submit" className="btn btn-dark w-100 text-uppercase fw-bold" disabled={submitting}>
                {submitting ? 'Signing in...' : 'Sign In'}
              </button>
            </form>
          </div>

          <div className="card-footer bg-white border-top border-4 border-dark text-center">
            <span className="small text-uppercase fw-semibold me-1">No account yet?</span>
            <Link to="/register" className="text-dark fw-bold text-uppercase">
              Register
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
}