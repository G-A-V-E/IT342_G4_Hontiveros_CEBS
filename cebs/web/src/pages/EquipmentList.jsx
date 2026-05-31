import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { toast } from 'react-toastify';
import { getAllEquipment } from '../services/api';
import Loader from '../components/Loader';

function isAvailableStatus(status) {
  return String(status || '').toLowerCase() === 'available';
}

function normalizeCategory(category) {
  if (!category) return 'No Category';
  if (typeof category === 'string') return category;
  return category.name || category.label || 'No Category';
}

export default function EquipmentList() {
  const [equipment, setEquipment] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchEquipment = async () => {
      try {
        const response = await getAllEquipment();
        setEquipment(response.data.data || []);
      } catch (error) {
        const errorMsg = error.response?.data?.message || error.message || 'Server Error';
        toast.error(`Unable to load equipment: ${errorMsg}`);
      } finally {
        setLoading(false);
      }
    };

    fetchEquipment();
  }, []);

  const availableCount = useMemo(
    () => equipment.filter((item) => isAvailableStatus(item.status)).length,
    [equipment]
  );

  if (loading) return <Loader />;

  return (
    <div className="page-container">
      <div className="toolbar">
        <div>
          <span className="brand-badge">Browse inventory</span>
          <h1 className="h2 fw-black mt-3 mb-2">Equipment catalog</h1>
          <p className="section-subtitle mb-0">
            Find available campus equipment, check status, and open the detail page in one click.
          </p>
        </div>

        <div className="text-lg-end">
          <p className="mb-1 fw-bold">Total items</p>
          <h2 className="h1 mb-0">{equipment.length}</h2>
          <small className="text-muted">{availableCount} currently available</small>
        </div>
      </div>

      {equipment.length === 0 ? (
        <div className="empty-state">
          <h3>No equipment listed yet</h3>
          <p className="section-subtitle mt-2">
            Once items are added, they will appear here for students and staff to browse.
          </p>
        </div>
      ) : (
        <div className="row g-4">
          {equipment.map((item) => {
            const isAvailable = isAvailableStatus(item.status);

            return (
              <div key={item.id} className="col-12 col-md-6 col-xl-4">
                <div className="card h-100">
                  <div className="card-body d-flex flex-column">
                    <div className="d-flex align-items-start justify-content-between gap-3 mb-3">
                      <div className="me-2">
                        <h2 className="h5 card-title mb-1">{item.name}</h2>
                        <p className="card-subtitle mb-0">{normalizeCategory(item.category)}</p>
                      </div>
                      <span className={`badge bg-${isAvailable ? 'success' : 'danger'}`}>
                        {String(item.status || 'unknown').toUpperCase()}
                      </span>
                    </div>

                    <p className="card-text flex-grow-1">
                      {item.description ? item.description : 'No description available.'}
                    </p>

                    <div className="d-flex flex-wrap gap-2 mb-3">
                      <span className="brand-badge">{item.quantityAvailable} available</span>
                      <span className="brand-badge">
                        {isAvailable ? 'Ready to borrow' : 'Currently unavailable'}
                      </span>
                    </div>

                    <Link to={`/equipment/${item.id}`} className="btn btn-primary w-100 mt-auto">
                      View details
                    </Link>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
