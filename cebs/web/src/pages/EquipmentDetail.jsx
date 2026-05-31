import { useEffect, useMemo, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { createBorrowRequest, getEquipmentById, normalizeApiError } from '../services/api';

function formatStatus(status) {
  if (!status) return 'UNKNOWN';
  return String(status).replace(/_/g, ' ').toUpperCase();
}

export default function EquipmentDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { authReady, isAuthenticated, isAdmin } = useAuth();

  const [equipment, setEquipment] = useState(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [form, setForm] = useState({
    requestDate: '',
    returnDate: '',
    purpose: '',
  });
  const [formErrors, setFormErrors] = useState({});

  const canBorrow = useMemo(() => isAuthenticated && !isAdmin, [isAdmin, isAuthenticated]);

  useEffect(() => {
    let cancelled = false;

    async function loadEquipment() {
      setLoading(true);
      setError('');

      try {
        const response = await getEquipmentById(id);
        const payload = response?.data?.data ?? response?.data ?? null;

        if (!cancelled) {
          setEquipment(payload);
        }
      } catch (requestError) {
        if (!cancelled) {
          setError(normalizeApiError(requestError));
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    }

    if (authReady && id) {
      loadEquipment();
    }

    return () => {
      cancelled = true;
    };
  }, [authReady, id]);

  const validate = () => {
    const nextErrors = {};
    const requestDate = form.requestDate;
    const returnDate = form.returnDate;
    const purpose = form.purpose.trim();

    if (!requestDate) nextErrors.requestDate = 'Request date is required.';
    if (!returnDate) nextErrors.returnDate = 'Return date is required.';
    if (!purpose) nextErrors.purpose = 'Purpose is required.';
    if (requestDate && returnDate && new Date(returnDate) < new Date(requestDate)) {
      nextErrors.returnDate = 'Return date must be on or after the request date.';
    }

    setFormErrors(nextErrors);
    return Object.keys(nextErrors).length === 0;
  };

  const handleChange = (event) => {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
    setFormErrors((current) => ({ ...current, [name]: '' }));
    setError('');
    setSuccess('');
  };

  const handleSubmit = async (event) => {
    event.preventDefault();

    if (!validate()) {
      return;
    }

    setSubmitting(true);
    setError('');
    setSuccess('');

    try {
      await createBorrowRequest({
        equipmentId: Number(id),
        requestDate: form.requestDate,
        returnDate: form.returnDate,
        purpose: form.purpose.trim(),
      });

      setSuccess('Borrow request submitted successfully.');
      setForm({
        requestDate: '',
        returnDate: '',
        purpose: '',
      });

      navigate('/my-requests', { replace: true });
    } catch (requestError) {
      setError(normalizeApiError(requestError));
    } finally {
      setSubmitting(false);
    }
  };

  if (!authReady || loading) {
    return (
      <div className="container py-5">
        <div className="d-flex justify-content-center align-items-center" style={{ minHeight: '50vh' }}>
          <div className="spinner-border" role="status" aria-label="Loading equipment" />
        </div>
      </div>
    );
  }

  if (error && !equipment) {
    return (
      <div className="alert alert-danger border-2 border-dark text-uppercase fw-semibold">
        {error}
      </div>
    );
  }

  return (
    <div className="row g-4">
      <div className="col-12 col-lg-7">
        <div className="card border-4 border-dark shadow-sm">
          <div className="card-header bg-warning border-bottom border-4 border-dark">
            <h1 className="h4 mb-0 text-uppercase fw-bold">{equipment?.name || 'Equipment Detail'}</h1>
          </div>

          <div className="card-body bg-light">
            <div className="row g-3">
              <div className="col-12 col-md-5">
                <div className="border border-3 border-dark bg-white p-2 h-100">
                  {equipment?.imageUrl ? (
                    <img
                      src={equipment.imageUrl}
                      alt={equipment.name}
                      className="img-fluid w-100"
                      style={{ objectFit: 'cover', maxHeight: '300px' }}
                    />
                  ) : (
                    <div className="d-flex align-items-center justify-content-center bg-secondary text-white text-uppercase fw-bold" style={{ minHeight: '240px' }}>
                      No Image
                    </div>
                  )}
                </div>
              </div>

              <div className="col-12 col-md-7">
                <dl className="row mb-0">
                  <dt className="col-sm-5 text-uppercase">Category</dt>
                  <dd className="col-sm-7">{equipment?.category || '—'}</dd>

                  <dt className="col-sm-5 text-uppercase">Status</dt>
                  <dd className="col-sm-7">{formatStatus(equipment?.status)}</dd>

                  <dt className="col-sm-5 text-uppercase">Available</dt>
                  <dd className="col-sm-7">{equipment?.quantityAvailable ?? 0}</dd>

                  <dt className="col-sm-5 text-uppercase">Description</dt>
                  <dd className="col-sm-7">{equipment?.description || 'No description provided.'}</dd>
                </dl>
              </div>
            </div>

            {error && <div className="alert alert-danger mt-3 border-2 border-dark">{error}</div>}
            {success && <div className="alert alert-success mt-3 border-2 border-dark">{success}</div>}
          </div>
        </div>
      </div>

      <div className="col-12 col-lg-5">
        <div className="card border-4 border-dark shadow-sm">
          <div className="card-header bg-dark text-warning border-bottom border-4 border-black">
            <h2 className="h5 mb-0 text-uppercase fw-bold">{canBorrow ? 'Request Equipment' : 'Actions'}</h2>
          </div>

          <div className="card-body bg-light">
            {canBorrow ? (
              <form onSubmit={handleSubmit} noValidate>
                <div className="mb-3">
                  <label className="form-label text-uppercase fw-semibold" htmlFor="request-date">
                    Request Date
                  </label>
                  <input
                    id="request-date"
                    name="requestDate"
                    type="date"
                    className={`form-control border-3 border-dark ${formErrors.requestDate ? 'is-invalid' : ''}`}
                    value={form.requestDate}
                    onChange={handleChange}
                  />
                  {formErrors.requestDate && <div className="invalid-feedback">{formErrors.requestDate}</div>}
                </div>

                <div className="mb-3">
                  <label className="form-label text-uppercase fw-semibold" htmlFor="return-date">
                    Return Date
                  </label>
                  <input
                    id="return-date"
                    name="returnDate"
                    type="date"
                    className={`form-control border-3 border-dark ${formErrors.returnDate ? 'is-invalid' : ''}`}
                    value={form.returnDate}
                    onChange={handleChange}
                  />
                  {formErrors.returnDate && <div className="invalid-feedback">{formErrors.returnDate}</div>}
                </div>

                <div className="mb-3">
                  <label className="form-label text-uppercase fw-semibold" htmlFor="purpose">
                    Purpose
                  </label>
                  <textarea
                    id="purpose"
                    name="purpose"
                    rows="4"
                    className={`form-control border-3 border-dark ${formErrors.purpose ? 'is-invalid' : ''}`}
                    value={form.purpose}
                    onChange={handleChange}
                  />
                  {formErrors.purpose && <div className="invalid-feedback">{formErrors.purpose}</div>}
                </div>

                <button type="submit" className="btn btn-dark w-100 text-uppercase fw-bold" disabled={submitting}>
                  {submitting ? 'Submitting...' : 'Submit Request'}
                </button>
              </form>
            ) : (
              <div className="alert alert-info border-2 border-dark text-uppercase fw-semibold mb-0">
                Admin accounts can view equipment details but cannot submit borrow requests.
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}