import axios from 'axios';

// Get the API base URL from environment variables
const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Optional: Add an interceptor to include the authentication token
api.interceptors.request.use(
  (config) => {
    const json = localStorage.getItem('user');
    let token = null;

    try {
      if (json && json !== 'undefined' && json !== 'null') {
        const user = JSON.parse(json);
        token = user?.accessToken;
      }
    } catch (e) {
      console.error("Error parsing user from localStorage", e);
      localStorage.removeItem('user');
    }

    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// --- User/Auth Endpoints ---
export const login = (credentials) => api.post('/auth/login', credentials);
export const register = (userData) => api.post('/auth/register', userData);
export const verifyEmail = (token) => api.get(`/auth/verify-email?token=${token}`);
export const resendVerification = (email) => api.post('/auth/resend-verification', { email });
export const getAllUsers = () => api.get('/admin/users');
export const updateUserRole = (userId, role) => api.put(`/admin/users/${userId}/role`, null, { params: { role } });

// --- Equipment Endpoints ---
export const getAllEquipment = () => api.get('/equipment');
export const getEquipmentById = (id) => api.get(`/equipment/${id}`);
export const createEquipment = (equipmentData) => api.post('/equipment', equipmentData);
export const updateEquipment = (id, equipmentData) => api.put(`/equipment/${id}`, equipmentData);
export const deleteEquipment = (id) => api.delete(`/equipment/${id}`);

// --- Request Endpoints ---
export const createBorrowRequest = (requestData) => api.post('/borrow', requestData);
export const getMyRequests = (userId) => api.get(`/borrow/user/${userId}`);
export const getAllRequests = () => api.get('/borrow'); // For admin
export const approveRequest = (requestId) => api.put(`/borrow/${requestId}/approve`);
export const rejectRequest = (requestId) => api.put(`/borrow/${requestId}/reject`);
export const returnItem = (requestId) => api.put(`/borrow/${requestId}/return`);
export const sendReminder = (requestId) => api.post(`/borrow/${requestId}/reminder`);

// Add other API functions as needed

export default api;