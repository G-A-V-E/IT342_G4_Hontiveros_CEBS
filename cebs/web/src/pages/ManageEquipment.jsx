import { useEffect, useMemo, useState } from 'react';
import { toast } from 'react-toastify';
import { createEquipment, deleteEquipment, getAllEquipment, updateEquipment } from '../services/api';
import Loader from '../components/Loader';

const initialForm = {
  name: '',
  description: '',
  quantityAvailable: 1,
  status: 'available',
  category: '',
  imageUrl: '',
};

function normalizeEquipmentForm(equipment) {
  return {
    name: equipment?.name || '',
    description: equipment?.description || '',
    quantityAvailable: equipment?.quantityAvailable ?? 1,
    status: equipment?.status || 'available',
    category: equipment?.category || '',
    imageUrl: equipment?.imageUrl || '',
  };
}

export default function ManageEquipment() {
  const [equipment, setEquipment] = useState([]);
  const [form, setForm] = useState(initialForm);
  const [editing, setEditing] = useState(null);
  const [loading, setLoading] = useState(true);

  const fetchEquipment = async () => {
    try {
      const response = await getAllEquipment();
      setEquipment(response.data.data || []);
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to load equipment');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchEquipment();
  }, []);

  const handleSubmit = async (event) => {
    event.preventDefault();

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
      await fetchEquipment();
    } catch (error) {
      toast.error(error.response?.data?.message || 'Unable to save equipment');
    }
  };

  const handleEdit = (item) => {
    setEditing(item);
    setForm(normalizeEquipmentForm(item));
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this equipment item?')) return;

    try {
      await deleteEquipment(id);
      toast.success('Equipment deleted');
      await fetchEquipment();
    } catch (error) {
      toast.error(error.response?.data?.message || 'Unable to delete equipment');
    }
  };

  const totalAvailable = useMemo(
    () => equipment.filter((item) => String(item.status).toLowerCase() === 'available').length,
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
              <label className="form-label" htmlFor="equipment-name">
                Name
              </label>
              <input
                id="equipment-name"
                className="form-control"
                value={form.name}
                onChange={(event) => setForm({ ...form, name: event.target.value })}
                required
              />
            </div>

            <div className="mb-3">
              <label className="form-label" htmlFor="equipment-description">
                Description
              </label>
              <textarea
                id="equipment-description"
                className="form-control"
                rows="4"
                value={form.description}
                onChange={(event) => setForm({ ...form, description: event.target.value })}
              />
            </div>

            <div className="row g-3">
              <div className="col-12 col-md-6 mb-3">
                <label className="form-label" htmlFor="equipment-quantity">
                  Quantity available
                </label>
                <input
                  id="equipment-quantity"
                  type="number"
                  min="0"
                  className="form-control"
                  value={form.quantityAvailable}
                  onChange={(event) =>
                    setForm({
                      ...form,
                      quantityAvailable: Number.parseInt(event.target.value, 10) || 0,
                    })
                  }
                  required
                />
              </div>

              <div className="col-12 col-md-6 mb-3">
                <label className="form-label" htmlFor="equipment-status">
                  Status
                </label>
                <select
                  id="equipment-status"
                  className="form-select"
                  value={form.status}
                  onChange={(event) => setForm({ ...form, status: event.target.value })}
                  required
                >
                  <option value="available">available</option>
                  <option value="unavailable">unavailable</option>
                  <option value="maintenance">maintenance</option>
                </select>
              </div>
            </div>

            <div className="mb-3">
              <label className="form-label" htmlFor="equipment-category">
                Category
              </label>
              <input
                id="equipment-category"
                className="form-control"
                value={form.category}
                onChange={(event) => setForm({ ...form, category: event.target.value })}
                placeholder="Laboratory, Audio, Sports..."
                required
              />
            </div>

            <div className="mb-3">
              <label className="form-label" htmlFor="equipment-image-url">
                Image URL
              </label>
              <input
                id="equipment-image-url"
                className="form-control"
                value={form.imageUrl}
                onChange={(event) => setForm({ ...form, imageUrl: event.target.value })}
                placeholder="https://..."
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
                    <th>Category</th>
                    <th>Qty</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {equipment.map((item) => (
                    <tr key={item.id}>
                      <td className="fw-bold">{item.name}</td>
                      <td>{item.category}</td>
                      <td>{item.quantityAvailable}</td>
                      <td>
                        <span className={`badge bg-${String(item.status).toLowerCase() === 'available' ? 'success' : 'danger'}`}>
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
}
