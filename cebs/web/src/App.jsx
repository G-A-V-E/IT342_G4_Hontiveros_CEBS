import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import NavBar from './components/NavBar';
import PrivateRoute from './components/PrivateRoute';
import { useAuth } from './context/AuthContext';
import Home from './pages/Home';
import Login from './pages/Login';
import Register from './pages/Register';
import EquipmentList from './pages/EquipmentList';
import EquipmentDetail from './pages/EquipmentDetail';
import MyRequests from './pages/MyRequests';
import ManageUsers from './pages/ManageUsers';
import ManageEquipment from './pages/ManageEquipment';
import ManageRequests from './pages/ManageRequests';

function HomeRedirect() {
  const { authReady, isAuthenticated, isAdmin } = useAuth();

  if (!authReady) {
    return (
      <div className="container py-5 text-center">
        <div className="spinner-border" role="status" aria-label="Loading application" />
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Home />;
  }

  return <Navigate to={isAdmin ? '/manage-equipment' : '/my-requests'} replace />;
}

function AppRoutes() {
  return (
    <>
      <NavBar />
      <div className="container-fluid py-4">
        <Routes>
          <Route path="/" element={<HomeRedirect />} />
          <Route path="/equipment" element={<EquipmentList />} />
          <Route path="/equipment/:id" element={<EquipmentDetail />} />

          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          <Route
            path="/my-requests"
            element={
              <PrivateRoute allowedRoles={['USER']}>
                <MyRequests />
              </PrivateRoute>
            }
          />

          <Route
            path="/manage-users"
            element={
              <PrivateRoute allowedRoles={['ADMIN']}>
                <ManageUsers />
              </PrivateRoute>
            }
          />

          <Route
            path="/manage-equipment"
            element={
              <PrivateRoute allowedRoles={['ADMIN']}>
                <ManageEquipment />
              </PrivateRoute>
            }
          />

          <Route
            path="/manage-requests"
            element={
              <PrivateRoute allowedRoles={['ADMIN']}>
                <ManageRequests />
              </PrivateRoute>
            }
          />

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </div>
    </>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <AppRoutes />
    </BrowserRouter>
  );
}
