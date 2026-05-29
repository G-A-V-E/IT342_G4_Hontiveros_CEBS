import React from 'react';
import { Link } from 'react-router-dom';

const AdminDashboard = () => {
  return (
    <div className="container mt-4">
      <h1>Admin Dashboard</h1>
      <div className="row mt-4">
        <div className="col-md-4 mb-3">
          <div className="card">
            <div className="card-body">
              <h5 className="card-title">Manage Users</h5>
              <p className="card-text">Add, view, and update user roles.</p>
              <Link to="/admin/users" className="btn btn-primary">Go</Link>
            </div>
          </div>
        </div>
        <div className="col-md-4 mb-3">
          <div className="card">
            <div className="card-body">
              <h5 className="card-title">Manage Equipment</h5>
              <p className="card-text">Create, edit, delete equipment items.</p>
              <Link to="/admin/equipment" className="btn btn-primary">Go</Link>
            </div>
          </div>
        </div>
        <div className="col-md-4 mb-3">
          <div className="card">
            <div className="card-body">
              <h5 className="card-title">Manage Requests</h5>
              <p className="card-text">Approve, reject or view all requests.</p>
              <Link to="/admin/requests" className="btn btn-primary">Go</Link>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AdminDashboard;