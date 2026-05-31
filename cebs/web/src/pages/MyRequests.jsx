import { useCallback, useEffect, useMemo, useState } from 'react';
import { toast } from 'react-toastify';
import { getMyRequests, returnItem } from '../services/api';
import { useAuth } from '../context/AuthContext';
import Loader from '../components/Loader';

function normalizeStatus(status) {
  return String(status || '').toLowerCase();
}

export default function MyRequests() {
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(true);
  const { user } = useAuth();

  const fetchRequests = useCallback(async () => {
    if (!user?.id) return;

    try {
      const response = await getMyRequests();
      setRequests(response.data.data || []);
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to load requests');
    } finally {
      setLoading(false);
    }
  }, [user?.id]);

  useEffect(() => {
    fetchRequests();
  }, [fetchRequests]);

  const summary = useMemo(() => {
    const counts = { total: 0, pending: 0, approved: 0, returned: 0, rejected: 0 };
    requests.forEach((request) => {
      const status = normalizeStatus(request.status);
      counts.total += 1;
      if (counts[status] !== undefined) counts[status] += 1;
    });
    return counts;
  }, [requests]);

  const handleReturn = async (id) => {
    try {
      await returnItem(id);
      toast.success('Item returned successfully');
      fetchRequests();
    } catch (error) {
      toast.error(error.response?.data?.message || 'Unable to mark item as returned');
    }
  };

  if (loading) return <Loader />;

  return (
    <div className="page-container">
      <div className="toolbar">
        <div>
          <span className="brand-badge">My activity</span>
          <h1 className="h2 fw-black mt-3 mb-2">Borrow requests</h1>
          <p className="section-subtitle mb-0">
            Track your submitted requests and return approved equipment when finished.
          </p>
        </div>

        <div className="d-flex flex-wrap gap-2">
          <span className="brand-badge">Total {summary.total}</span>
          <span className="brand-badge">Pending {summary.pending}</span>
          <span className="brand-badge">Approved {summary.approved}</span>
        </div>
      </div>

      {requests.length === 0 ? (
        <div className="empty-state">
          <h3>No borrow requests yet</h3>
          <p className="section-subtitle mt-2">
            Once you request equipment, it will appear here with its approval status.
          </p>
        </div>
      ) : (
        <div className="table-responsive">
          <table className="table align-middle mb-0">
            <thead>
              <tr>
                <th>Equipment</th>
                <th>Request Date</th>
                <th>Return Date</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {requests.map((req) => {
                const status = normalizeStatus(req.status);
                const statusTone =
                  status === 'approved'
                    ? 'success'
                    : status === 'pending'
                      ? 'warning'
                      : status === 'returned'
                        ? 'info'
                        : 'danger';

                return (
                  <tr key={req.id}>
                    <td className="fw-bold">{req.equipment?.name || 'Unknown equipment'}</td>
                    <td>{req.requestDate}</td>
                    <td>{req.returnDate}</td>
                    <td>
                      <span className={`badge bg-${statusTone}`}>{String(req.status || '').toUpperCase()}</span>
                    </td>
                    <td>
                      {status === 'approved' ? (
                        <button className="btn btn-primary btn-sm" onClick={() => handleReturn(req.id)} type="button">
                          Return item
                        </button>
                      ) : (
                        <span className="text-muted">No action</span>
                      )}
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
