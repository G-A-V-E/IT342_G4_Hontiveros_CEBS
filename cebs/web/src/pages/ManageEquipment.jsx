import React, { useEffect, useMemo, useState } from 'react';
import { toast } from 'react-toastify';
import { createEquipment, deleteEquipment, getAllEquipment, updateEquipment } from '../services/api';
import Loader from '../components/Loader';

const initialForm = {
  name: '',
  description: '',
  quantityAvailable: 1,
  category: { id: 1 }
};

const ManageEquipment = () => {
  const [equipment, setEquipment] = useState([]);
  const [form, setForm] = useState(initialForm);
  const [editing, setEditing] = useState(null);
  const [loading, setLoading] = useState(true);

  const fetchEquipment = async () => {
    try {
      const res = await getAllEquipment();
      setEquipment(res.data.data || []);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to load equipment');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchEquipment();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      if (editing) {
        await updateEquipment(editing.id, form);
        toast.success('Equipment updated');
      } else {
        await createEquipment(form);
        toast.success('Equipment created');
      }

      setForm(initialForm);
      setEditing(null);
      fetchEquipment();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Unable to save equipment');
    }
  };

  const handleEdit = (item) => {
    setEditing(item);
    setForm({
      name: item.name || '',
      description: item.description || '',
      quantityAvailable: item.quantityAvailable ?? 1,
      category: item.category || { id: 1 }
    });
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this equipment item?')) return;

    try {
      await deleteEquipment(id);
      toast.success('Equipment deleted');
      fetchEquipment();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Unable to delete equipment');
    }
  };

  const totalAvailable = useMemo(
    () => equipment.filter((item) => item.status === 'available').length,
    [equipment]
  );

  if (loading) return <Loader />;

  return (
    <div className="page-container">
      <div className="toolbar">
        <div>
          <span className="brand-badge">Admin tools</span>
          <h1 className="h2 fw-black mt-3 mb-2">Manage equipment</h1>
          <p className="section-subtitle mb-0">
            Add new items, edit details, and keep inventory status accurate.
          </p>
        </div>

        <div className="text-lg-end">
          <p className="mb-1 fw-bold">Inventory count</p>
          <h2 className="h1 mb-0">{equipment.length}</h2>
          <small className="text-muted">{totalAvailable} currently available</small>
        </div>
      </div>

      <div className="detail-layout">
        <div className="detail-card">
          <span className="brand-badge mb-3">{editing ? 'Edit item' : 'Add item'}</span>
          <h2 className="h4 fw-black mb-2">{editing ? 'Update equipment' : 'Create equipment'}</h2>
          <p className="section-subtitle mb-4">
            Use this form to keep the catalog clean and easy to browse.
          </p>

          <form onSubmit={handleSubmit}>
            <div className="mb-3">
              <label className="form-label">Name</label>
              <input
                className="form-control"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                required
              />
            </div>

            <div className="mb-3">
              <label className="form-label">Description</label>
              <textarea
                className="form-control"
                rows="4"
                value={form.description}
                onChange={(e) => setForm({ ...form, description: e.target.value })}
              />
            </div>

            <div className="mb-3">
              <label className="form-label">Quantity available</label>
              <input
                type="number"
                min="1"
                className="form-control"
                value={form.quantityAvailable}
                onChange={(e) =>
                  setForm({
                    ...form,
                    quantityAvailable: Number.parseInt(e.target.value, 10) || 1
                  })
                }
                required
              />
            </div>

            <div className="d-flex gap-2">
              <button className="btn btn-primary flex-grow-1" type="submit">
                {editing ? 'Update equipment' : 'Create equipment'}
              </button>
              {editing && (
                <button
                  className="btn btn-light"
                  type="button"
                  onClick={() => {
                    setEditing(null);
                    setForm(initialForm);
                  }}
                >
                  Cancel
                </button>
              )}
            </div>
          </form>
        </div>

        <div className="detail-card">
          <h2 className="h4 fw-black mb-3">Current items</h2>

          {equipment.length === 0 ? (
            <div className="empty-state">
              <h3>No equipment yet</h3>
              <p className="section-subtitle mt-2">Add your first item using the form beside this panel.</p>
            </div>
          ) : (
            <div className="table-responsive">
              <table className="table align-middle mb-0">
                <thead>
                  <tr>
                    <th>Name</th>
                    <th>Quantity</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {equipment.map((item) => (
                    <tr key={item.id}>
                      <td className="fw-bold">{item.name}</td>
                      <td>{item.quantityAvailable}</td>
                      <td>
                        <span className={`badge bg-${item.status === 'available' ? 'success' : 'danger'}`}>
                          {item.status}
                        </span>
                      </td>
                      <td>
                        <div className="d-flex gap-2 flex-wrap">
                          <button
                            className="btn btn-sm btn-outline-primary"
                            type="button"
                            onClick={() => handleEdit(item)}
                          >
                            Edit
                          </button>
                          <button
                            className="btn btn-sm btn-outline-danger"
                            type="button"
                            onClick={() => handleDelete(item.id)}
                          >
                            Delete
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default ManageEquipment;
