import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import { getAllUsers, updateUserRole } from '../services/api';
import Loader from '../components/Loader';

const ManageUsers = () => {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);

  const fetchUsers = async () => {
    try {
      const res = await getAllUsers();
      setUsers(res.data.data || []);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to load users');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchUsers();
  }, []);

  const handleRoleChange = async (id, role) => {
    try {
      await updateUserRole(id, role);
      toast.success('Role updated');
      fetchUsers();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Unable to update role');
    }
  };

  if (loading) return <Loader />;

  return (
    <div className="page-container">
      <div className="toolbar">
        <div>
          <span className="brand-badge">Admin tools</span>
          <h1 className="h2 fw-black mt-3 mb-2">Manage users</h1>
          <p className="section-subtitle mb-0">
            Update roles quickly and keep the account list organized.
          </p>
        </div>
      </div>

      {users.length === 0 ? (
        <div className="empty-state">
          <h3>No users found</h3>
          <p className="section-subtitle mt-2">User accounts will appear here once they register.</p>
        </div>
      ) : (
        <div className="table-responsive">
          <table className="table align-middle mb-0">
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Role</th>
                <th>Change role</th>
              </tr>
            </thead>
            <tbody>
              {users.map((user) => (
                <tr key={user.id}>
                  <td className="fw-bold">
                    {user.firstName} {user.lastName}
                  </td>
                  <td>{user.email}</td>
                  <td>
                    <span className={`badge bg-${user.role === 'admin' ? 'danger' : 'secondary'}`}>
                      {user.role}
                    </span>
                  </td>
                  <td>
                    <select
                      className="form-select form-select-sm"
                      value={user.role}
                      onChange={(e) => handleRoleChange(user.id, e.target.value)}
                    >
                      <option value="user">User</option>
                      <option value="admin">Admin</option>
                    </select>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};

export default ManageUsers;
