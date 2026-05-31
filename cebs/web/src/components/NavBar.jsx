import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

function normalizeRole(role) {
  if (!role) return '';
  return String(role).replace(/^ROLE_/, '').toUpperCase();
}

export default function NavBar() {
  const navigate = useNavigate();
  const { authReady, isAuthenticated, user, isAdmin, logout } = useAuth();

  const handleLogout = async () => {
    await logout();
    navigate('/login', { replace: true });
  };

  const linkClass = ({ isActive }) =>
    `nav-link fw-semibold text-uppercase border border-2 border-dark me-2 mb-2 ${
      isActive ? 'active bg-warning text-dark' : 'bg-light text-dark'
    }`;

  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-dark border-bottom border-4 border-black shadow-sm">
      <div className="container-fluid">
        <NavLink className="navbar-brand fw-bold text-uppercase" to="/">
          CEBS
        </NavLink>

        <button
          className="navbar-toggler"
          type="button"
          data-bs-toggle="collapse"
          data-bs-target="#cebsNavbar"
          aria-controls="cebsNavbar"
          aria-expanded="false"
          aria-label="Toggle navigation"
        >
          <span className="navbar-toggler-icon" />
        </button>

        <div className="collapse navbar-collapse" id="cebsNavbar">
          <div className="navbar-nav me-auto mt-3 mt-lg-0">
            {!authReady ? (
              <span className="navbar-text text-warning fw-semibold text-uppercase">Loading auth...</span>
            ) : (
              <>
                {isAuthenticated && normalizeRole(user?.role) === 'USER' && (
                  <NavLink to="/my-requests" className={linkClass}>
                    My Requests
                  </NavLink>
                )}

                {isAuthenticated && isAdmin && (
                  <>
                    <NavLink to="/manage-equipment" className={linkClass}>
                      Equipment
                    </NavLink>
                    <NavLink to="/manage-requests" className={linkClass}>
                      Requests
                    </NavLink>
                    <NavLink to="/manage-users" className={linkClass}>
                      Users
                    </NavLink>
                  </>
                )}
              </>
            )}
          </div>

          <div className="d-flex flex-column flex-lg-row align-items-lg-center gap-2">
            {authReady && isAuthenticated ? (
              <>
                <span className="badge text-bg-warning text-uppercase border border-2 border-dark">
                  {normalizeRole(user?.role) || 'USER'}
                </span>
                <span className="text-white small text-uppercase">{user?.firstName || user?.email || 'Signed In'}</span>
                <button type="button" className="btn btn-outline-warning text-uppercase fw-semibold" onClick={handleLogout}>
                  Logout
                </button>
              </>
            ) : authReady ? (
              <>
                <NavLink to="/login" className="btn btn-outline-light text-uppercase fw-semibold">
                  Login
                </NavLink>
                <NavLink to="/register" className="btn btn-warning text-uppercase fw-semibold">
                  Register
                </NavLink>
              </>
            ) : (
              <span className="text-white small text-uppercase">Please wait</span>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
}