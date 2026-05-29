import React from 'react';
import { Link } from 'react-router-dom';

const Home = () => {
  return (
    <div className="page-container">
      <section className="hero-panel">
        <div className="row align-items-center g-4">
          <div className="col-lg-7">
            <span className="brand-badge">Fast, organized, and campus-ready</span>
            <h1 className="hero-title mt-3">Borrow equipment without the paperwork headache.</h1>
            <p className="hero-copy">
              CEBS helps students and staff request, track, and return campus equipment in one clean dashboard.
              Find what you need quickly and manage approvals with less back-and-forth.
            </p>
            <div className="hero-actions">
              <Link className="btn btn-primary btn-lg" to="/equipment">
                Browse Equipment
              </Link>
              <Link className="btn btn-light btn-lg" to="/register">
                Get Started
              </Link>
            </div>
          </div>

          <div className="col-lg-5">
            <div className="page-card">
              <h2 className="h4 fw-black mb-3">Everything you need in one place</h2>
              <ul className="pill-list">
                <li>Quick requests</li>
                <li>Easy approvals</li>
                <li>Borrow tracking</li>
                <li>Admin tools</li>
              </ul>
              <div className="stat-grid">
                <div className="stat-card">
                  <span className="stat-label">Find</span>
                  <p className="stat-value">Available items fast</p>
                </div>
                <div className="stat-card">
                  <span className="stat-label">Request</span>
                  <p className="stat-value">One simple form</p>
                </div>
                <div className="stat-card">
                  <span className="stat-label">Manage</span>
                  <p className="stat-value">Clear status updates</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>
  );
};

export default Home;
