import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { toast } from 'react-toastify';
import { createBorrowRequest, getEquipmentById } from '../services/api';
import { useAuth } from '../context/AuthContext';
import Loader from '../components/Loader';

const EquipmentDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const [item, setItem] = useState(null);
  const [form, setForm] = useState({ requestDate: '', returnDate: '', purpose: '' });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchEquipment = async () => {
      try {
        const res = await getEquipmentById(id);
        setItem(res.data.data);
      } catch (err) {
        toast.error('Failed to load equipment details');
      } finally {
        setLoading(false);
      }
    };

    fetchEquipment();
  }, [id]);

  const handleBorrow = async (e) => {
    e.preventDefault();

    if (!user) {
      navigate('/login');
      return;
    }

    try {
      await createBorrowRequest({
        userId: user.id,
        equipmentId: id,
        ...form
      });
      toast.success('Borrow request submitted!');
      navigate('/my-requests');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Error submitting request');
    }
  };

  if (loading) return <Loader />;

  if (!item) {
    return (
      <div className="page-container">
        <div className="empty-state">
          <h3>Equipment not found</h3>
          <p className="section-subtitle mt-2">The selected item could not be loaded.</p>
        </div>
      </div>
    );
  }

  const isAvailable = item.status === 'available';
  const statusTone = isAvailable ? 'success' : 'danger';

  return (
    <div className="page-container">
      <div className="toolbar">
        <div>
          <span className="brand-badge">Equipment details</span>
          <h1 className="h2 fw-black mt-3 mb-2">{item.name}</h1>
          <p className="section-subtitle mb-0">
            Review the item information and submit a borrow request if it is available.
          </p>
        </div>
        <span className={`badge bg-${statusTone}`}>{item.status}</span>
      </div>

      <div className="detail-layout">
        <div className="detail-card">
          <h2 className="h4 fw-black mb-3">Item overview</h2>
          <p className="mb-4">{item.description || 'No description available.'}</p>

          <ul className="pill-list">
            <li>Category: {item.category?.name || 'N/A'}</li>
            <li>Available: {item.quantityAvailable}</li>
            <li>Status: {item.status}</li>
          </ul>
        </div>

        {isAvailable ? (
          <div className="detail-card">
            <span className="brand-badge mb-3">Borrow this item</span>
            <h2 className="h4 fw-black mb-2">Request form</h2>
            <p className="section-subtitle mb-4">
              Choose your borrow dates and explain what the equipment will be used for.
            </p>

            <form onSubmit={handleBorrow}>
              <div className="mb-3">
                <label className="form-label">Request Date</label>
                <input
                  type="date"
                  className="form-control"
                  value={form.requestDate}
                  onChange={(e) => setForm({ ...form, requestDate: e.target.value })}
                  required
                />
              </div>

              <div className="mb-3">
                <label className="form-label">Return Date</label>
                <input
                  type="date"
                  className="form-control"
                  value={form.returnDate}
                  onChange={(e) => setForm({ ...form, returnDate: e.target.value })}
                  required
                />
              </div>

              <div className="mb-4">
                <label className="form-label">Purpose</label>
                <textarea
                  className="form-control"
                  rows="4"
                  placeholder="Describe how you’ll use the equipment"
                  value={form.purpose}
                  onChange={(e) => setForm({ ...form, purpose: e.target.value })}
                  required
                />
              </div>

              <button type="submit" className="btn btn-primary w-100 btn-lg">
                Submit request
              </button>
            </form>
          </div>
        ) : (
          <div className="detail-card">
            <span className="brand-badge mb-3">Unavailable</span>
            <h2 className="h4 fw-black mb-2">Not currently borrowable</h2>
            <p className="section-subtitle mb-0">
              This item is not available right now. Check back later or browse other equipment.
            </p>
          </div>
        )}
      </div>
    </div>
  );
};

export default EquipmentDetail;
