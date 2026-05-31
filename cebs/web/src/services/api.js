import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_URL ?? '/api/v1';
const ACCESS_TOKEN_KEY = 'cebs_access_token';
const AUTH_USER_KEY = 'cebs_auth_user';
const REFRESH_TOKEN_KEY = 'cebs_refresh_token';
const REQUEST_TIMEOUT_MS = 15000;

let accessToken = null;
let refreshPromise = null;

const isBrowser = typeof window !== 'undefined';

function safeParse(value) {
  if (!value) return null;

  try {
    return JSON.parse(value);
  } catch {
    return null;
  }
}

function readStoredToken() {
  if (!isBrowser) return null;
  return sessionStorage.getItem(ACCESS_TOKEN_KEY);
}

function readStoredUser() {
  if (!isBrowser) return null;
  return safeParse(sessionStorage.getItem(AUTH_USER_KEY));
}

function readStoredRefreshToken() {
  if (!isBrowser) return null;
  return sessionStorage.getItem(REFRESH_TOKEN_KEY);
}

function persistAuthSession(token, user, refreshToken = undefined) {
  if (!isBrowser) return;

  if (token) {
    sessionStorage.setItem(ACCESS_TOKEN_KEY, token);
  } else {
    sessionStorage.removeItem(ACCESS_TOKEN_KEY);
  }

  if (user) {
    sessionStorage.setItem(AUTH_USER_KEY, JSON.stringify(user));
  } else {
    sessionStorage.removeItem(AUTH_USER_KEY);
  }

  if (refreshToken !== undefined) {
    if (refreshToken) {
      sessionStorage.setItem(REFRESH_TOKEN_KEY, refreshToken);
    } else {
      sessionStorage.removeItem(REFRESH_TOKEN_KEY);
    }
  }
}

function unwrapPayload(response) {
  return response?.data?.data ?? response?.data ?? null;
}

function normalizePageResponse(response) {
  const payload = unwrapPayload(response);
  const content = Array.isArray(payload?.content) ? payload.content : Array.isArray(payload) ? payload : [];

  return {
    ...response,
    data: {
      data: content,
      content,
      page: payload?.page ?? null,
      size: payload?.size ?? null,
      totalElements: payload?.totalElements ?? null,
      totalPages: payload?.totalPages ?? null,
      first: payload?.first ?? null,
      last: payload?.last ?? null,
    },
  };
}

function normalizeItemResponse(response) {
  const payload = unwrapPayload(response);
  return {
    ...response,
    data: {
      data: payload,
      item: payload,
    },
  };
}

function normalizeEquipmentPayload(equipmentData) {
  const categoryValue =
    typeof equipmentData?.category === 'string'
      ? equipmentData.category
      : equipmentData?.category?.name || equipmentData?.category?.label || 'General';

  return {
    name: equipmentData?.name || '',
    description: equipmentData?.description || '',
    quantityAvailable: Number(equipmentData?.quantityAvailable) || 1,
    status: equipmentData?.status || 'available',
    category: categoryValue,
    imageUrl: equipmentData?.imageUrl || '',
  };
}

export function getAuthToken() {
  return accessToken ?? readStoredToken();
}

export function getStoredAuthUser() {
  return readStoredUser();
}

export function getStoredRefreshToken() {
  return readStoredRefreshToken();
}

export function setAuthToken(token, user = undefined, refreshToken = undefined) {
  accessToken = token || null;
  persistAuthSession(accessToken, user ?? readStoredUser(), refreshToken);

  if (accessToken) {
    api.defaults.headers.common.Authorization = `Bearer ${accessToken}`;
  } else {
    delete api.defaults.headers.common.Authorization;
  }
}

export function clearAuthStorage() {
  accessToken = null;

  if (isBrowser) {
    sessionStorage.removeItem(ACCESS_TOKEN_KEY);
    sessionStorage.removeItem(AUTH_USER_KEY);
    sessionStorage.removeItem(REFRESH_TOKEN_KEY);
  }

  delete api.defaults.headers.common.Authorization;
}

export function normalizeApiError(error) {
  if (!error) return 'An unexpected error occurred.';
  if (typeof error === 'string') return error;

  if (error.code === 'ECONNABORTED') {
    return 'Request timed out. Please try again.';
  }

  if (error.message === 'Network Error') {
    return 'Network error. Please check your connection and try again.';
  }

  const responseData = error?.response?.data;
  const status = error?.response?.status;

  if (responseData?.fieldErrors && typeof responseData.fieldErrors === 'object') {
    const details = Object.values(responseData.fieldErrors)
      .map((value) => (typeof value === 'string' ? value : String(value)))
      .filter(Boolean);

    if (details.length > 0) {
      return details.join(', ');
    }
  }

  if (Array.isArray(responseData?.errors) && responseData.errors.length > 0) {
    return responseData.errors
      .map((item) => (typeof item === 'string' ? item : item?.message || item?.defaultMessage || JSON.stringify(item)))
      .filter(Boolean)
      .join(', ');
  }

  if (typeof responseData === 'string' && responseData.trim()) {
    return responseData;
  }

  if (responseData?.message) {
    return responseData.message;
  }

  if (responseData?.error) {
    return responseData.error;
  }

  if (status === 401) {
    return 'Your session expired. Please sign in again.';
  }

  if (status === 403) {
    return 'You do not have permission to perform this action.';
  }

  return error?.message || 'An unexpected error occurred.';
}

function isPublicAuthEndpoint(url = '') {
  return /\/auth\/(login|register|refresh|logout)$/i.test(url);
}

export const api = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true,
  timeout: REQUEST_TIMEOUT_MS,
  headers: {
    'Content-Type': 'application/json',
  },
});

async function refreshAccessToken() {
  if (!refreshPromise) {
    const refreshToken = readStoredRefreshToken();

    if (!refreshToken) {
      return null;
    }

    refreshPromise = api
      .post(
        '/auth/refresh',
        { refreshToken },
        {
          skipAuthRefresh: true,
          withCredentials: true,
        }
      )
      .then((response) => {
        const payload = response?.data?.data ?? response?.data ?? {};
        const nextToken = payload.accessToken || payload.token || null;
        const nextRefreshToken = payload.refreshToken || refreshToken;

        if (nextToken) {
          setAuthToken(nextToken, undefined, nextRefreshToken);
        }

        return nextToken;
      })
      .finally(() => {
        refreshPromise = null;
      });
  }

  return refreshPromise;
}

api.interceptors.request.use((config) => {
  const token = getAuthToken();

  if (token) {
    config.headers = config.headers || {};
    config.headers.Authorization = `Bearer ${token}`;
  }

  config.withCredentials = true;
  return config;
});

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error?.config || {};

    if (
      error?.response?.status === 401 &&
      !originalRequest.skipAuthRefresh &&
      !originalRequest._retry &&
      !isPublicAuthEndpoint(originalRequest.url)
    ) {
      originalRequest._retry = true;

      try {
        const nextToken = await refreshAccessToken();

        if (nextToken) {
          originalRequest.headers = originalRequest.headers || {};
          originalRequest.headers.Authorization = `Bearer ${nextToken}`;
          return api(originalRequest);
        }
      } catch (refreshError) {
        clearAuthStorage();
        return Promise.reject(refreshError);
      }

      clearAuthStorage();
    }

    return Promise.reject(error);
  }
);

export const login = (credentials) => api.post('/auth/login', credentials, { skipAuthRefresh: true });
export const register = (userData) => api.post('/auth/register', userData, { skipAuthRefresh: true });
export const refreshAuth = (refreshToken = getStoredRefreshToken()) =>
  api.post('/auth/refresh', { refreshToken }, { skipAuthRefresh: true, withCredentials: true });
export const logoutAuth = (refreshToken = getStoredRefreshToken()) =>
  api.post('/auth/logout', { refreshToken }, { skipAuthRefresh: true, withCredentials: true });

// --- User/Auth Endpoints ---
export const getAllUsers = () => api.get('/admin/users').then(normalizePageResponse);
export const updateUserRole = (userId, role) => api.patch(`/admin/users/${userId}/role`, { role });

// --- Equipment Endpoints ---
export const getAllEquipment = () => api.get('/equipment').then(normalizePageResponse);
export const getEquipmentById = (id) => api.get(`/equipment/${id}`).then(normalizeItemResponse);
export const createEquipment = (equipmentData) => api.post('/equipment', normalizeEquipmentPayload(equipmentData));
export const updateEquipment = (id, equipmentData) => api.put(`/equipment/${id}`, normalizeEquipmentPayload(equipmentData));
export const deleteEquipment = (id) => api.delete(`/equipment/${id}`);

// --- Request Endpoints ---
export const createBorrowRequest = (requestData) => api.post('/borrow-requests', requestData).then(normalizeItemResponse);
export const getMyRequests = () => api.get('/borrow-requests').then(normalizePageResponse);
export const getAllRequests = () => api.get('/admin/borrow-requests').then(normalizePageResponse);
export const updateBorrowRequestStatus = (requestId, status, reason = '') =>
  api.patch(`/admin/borrow-requests/${requestId}/status`, { status, reason });

export const approveRequest = (requestId) => updateBorrowRequestStatus(requestId, 'APPROVED');
export const rejectRequest = (requestId) => updateBorrowRequestStatus(requestId, 'REJECTED');
export const returnItem = (requestId) => api.delete(`/borrow-requests/${requestId}`);

if (isBrowser) {
  const storedToken = readStoredToken();
  if (storedToken) {
    accessToken = storedToken;
    api.defaults.headers.common.Authorization = `Bearer ${storedToken}`;
  }
}

export default api;
