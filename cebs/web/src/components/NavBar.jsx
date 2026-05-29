import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const NavBar = () => {
  const { user, logout } = useAuth();

  return (
    <nav className="navbar navbar-expand-lg sticky-top">
      <div className="container py-1">
        <Link className="navbar-brand d-flex align-items-center gap-2" to="/">
          <span className="brand-badge">CEBS</span>
          <span className="d-none d-sm-inline">Campus Equipment Borrowing System</span>
        </Link>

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
          <ul className="navbar-nav me-auto mb-2 mb-lg-0 gap-lg-1">
            <li className="nav-item">
              <Link className="nav-link px-lg-3" to="/">Home</Link>
            </li>
            <li className="nav-item">
              <Link className="nav-link px-lg-3" to="/equipment">Equipment</Link>
            </li>
            {user && (
              <li className="nav-item">
                <Link className="nav-link px-lg-3" to="/my-requests">My Requests</Link>
              </li>
            )}
            {user?.role === 'admin' && (
              <li className="nav-item dropdown">
                <button
                  className="nav-link dropdown-toggle btn btn-link px-lg-3"
                  data-bs-toggle="dropdown"
                  aria-expanded="false"
                  type="button"
                >
                  Admin
                </button>
                <ul className="dropdown-menu">
                  <li><Link className="dropdown-item" to="/admin/dashboard">Dashboard</Link></li>
                  <li><Link className="dropdown-item" to="/admin/users">Manage Users</Link></li>
                  <li><Link className="dropdown-item" to="/admin/equipment">Manage Equipment</Link></li>
                  <li><Link className="dropdown-item" to="/admin/requests">Manage Requests</Link></li>
                </ul>
              </li>
            )}
          </ul>

          <div className="d-flex flex-column flex-lg-row align-items-stretch align-items-lg-center gap-2">
            {user ? (
              <>
                <div className="d-flex align-items-center gap-2 me-lg-2">
                  <span className="brand-badge">{user.role}</span>
                  <span className="fw-bold">Hi, {user.firstName}</span>
                </div>
                <button className="btn btn-light" onClick={logout} type="button">
                  Logout
                </button>
              </>
            ) : (
              <>
                <Link className="btn btn-light" to="/login">
                  Login
                </Link>
                <Link className="btn btn-primary" to="/register">
                  Create Account
                </Link>
              </>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
};

export default NavBar;
