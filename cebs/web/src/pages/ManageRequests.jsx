import { useEffect, useMemo, useState } from 'react';
import { toast } from 'react-toastify';
import { approveRequest, getAllRequests, rejectRequest } from '../services/api';
import Loader from '../components/Loader';

function normalizeStatus(status) {
  return String(status || '').toLowerCase();
}

export default function ManageRequests() {
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(true);

  const fetchRequests = async () => {
    try {
      const response = await getAllRequests();
      setRequests(response.data.data || []);
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to load requests');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchRequests();
  }, []);

  const statusSummary = useMemo(() => {
    const summary = { total: 0, pending: 0, approved: 0, rejected: 0, returned: 0 };
    requests.forEach((request) => {
      const status = normalizeStatus(request.status);
      summary.total += 1;
      if (summary[status] !== undefined) summary[status] += 1;
    });
    return summary;
  }, [requests]);

  const handleApprove = async (id) => {
    try {
      await approveRequest(id);
      toast.success('Request approved');
      fetchRequests();
    } catch (error) {
      toast.error(error.response?.data?.message || 'Unable to approve request');
    }
  };

  const handleReject = async (id) => {
    try {
      await rejectRequest(id);
      toast.success('Request rejected');
      fetchRequests();
    } catch (error) {
      toast.error(error.response?.data?.message || 'Unable to reject request');
    }
  };

  if (loading) return <Loader />;

  return (
    <div className="page-container">
      <div className="toolbar">
        <div>
          <span className="brand-badge">Approval queue</span>
          <h1 className="h2 fw-black mt-3 mb-2">Manage requests</h1>
          <p className="section-subtitle mb-0">
            Review all borrow requests and take action on pending items.
          </p>
        </div>

        <div className="d-flex flex-wrap gap-2">
          <span className="brand-badge">Total {statusSummary.total}</span>
          <span className="brand-badge">Pending {statusSummary.pending}</span>
          <span className="brand-badge">Approved {statusSummary.approved}</span>
        </div>
      </div>

      {requests.length === 0 ? (
        <div className="empty-state">
          <h3>No requests yet</h3>
          <p className="section-subtitle mt-2">Borrow requests will appear here for review.</p>
        </div>
      ) : (
        <div className="table-responsive">
          <table className="table align-middle mb-0">
            <thead>
              <tr>
                <th>User</th>
                <th>Equipment</th>
                <th>Dates</th>
                <th>Purpose</th>
                <th>Status</th>
                <th>Actions</th>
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
                    <td className="fw-bold">
                      {req.user?.firstName} {req.user?.lastName}
                    </td>
                    <td>{req.equipment?.name || 'Unknown equipment'}</td>
                    <td>
                      {req.requestDate} → {req.returnDate}
                    </td>
                    <td className="text-truncate" style={{ maxWidth: '280px' }}>
                      {req.purpose}
                    </td>
                    <td>
                      <span className={`badge bg-${statusTone}`}>{String(req.status || '').toUpperCase()}</span>
                    </td>
                    <td>
                      {status === 'pending' ? (
                        <div className="d-flex gap-2 flex-wrap">
                          <button
                            className="btn btn-sm btn-primary"
                            type="button"
                            onClick={() => handleApprove(req.id)}
                          >
                            Approve
                          </button>
                          <button
                            className="btn btn-sm btn-outline-danger"
                            type="button"
                            onClick={() => handleReject(req.id)}
                          >
                            Reject
                          </button>
                        </div>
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
