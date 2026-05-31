import { Link } from 'react-router-dom';

const actions = [
  {
    title: 'Manage Users',
    description: 'Add, view, and update user roles.',
    to: '/manage-users',
  },
  {
    title: 'Manage Equipment',
    description: 'Create, edit, and delete equipment items.',
    to: '/manage-equipment',
  },
  {
    title: 'Manage Requests',
    description: 'Approve, reject, or review all borrow requests.',
    to: '/manage-requests',
  },
];

export default function AdminDashboard() {
  return (
    <div className="page-container">
      <div className="toolbar">
        <div>
          <span className="brand-badge">Admin dashboard</span>
          <h1 className="h2 fw-black mt-3 mb-2">Control center</h1>
          <p className="section-subtitle mb-0">
            Quick access to the backend-connected admin workflows.
          </p>
        </div>
      </div>

      <div className="row g-4">
        {actions.map((action) => (
          <div className="col-12 col-md-4" key={action.to}>
            <div className="card h-100">
              <div className="card-body d-flex flex-column">
                <h2 className="h5 card-title">{action.title}</h2>
                <p className="card-text flex-grow-1">{action.description}</p>
                <Link to={action.to} className="btn btn-primary w-100 mt-auto">
                  Open
                </Link>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
