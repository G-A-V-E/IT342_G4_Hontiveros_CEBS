import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

function normalizeRole(role) {
  if (!role) return '';
  return String(role).replace(/^ROLE_/, '').toUpperCase();
}

export default function PrivateRoute({ children, allowedRoles }) {
  const location = useLocation();
  const { authReady, isAuthenticated, user } = useAuth();

  if (!authReady) {
    return (
      <div className="container py-5">
        <div className="d-flex justify-content-center align-items-center" style={{ minHeight: '40vh' }}>
          <div className="spinner-border" role="status" aria-label="Loading" />
        </div>
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace state={{ from: location }} />;
  }

  if (Array.isArray(allowedRoles) && allowedRoles.length > 0) {
    const currentRole = normalizeRole(user?.role);
    const hasAccess = allowedRoles.some((role) => normalizeRole(role) === currentRole);

    if (!hasAccess) {
      return <Navigate to="/" replace />;
    }
  }

  return children;
}