import axios from 'axios';
import { API_BASE_URL, TENANT_ID } from '../utils/constants';

// Create axios instance with base configuration
const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
    'X-Tenant-ID': TENANT_ID
  },
  timeout: 5000 // Add timeout so it fails faster if backend is down
});

// Request interceptor to add JWT token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('authToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    
    // For FormData, remove Content-Type to let browser set it with boundary
    if (config.data instanceof FormData) {
      delete config.headers['Content-Type'];
    }
    
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor for token expiration and network errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    // Handle network errors (backend not available) - fail silently for mock mode
    if (!error.response) {
      // Network error - backend is not running
      // In mock mode, we'll let the calling code handle this gracefully
      const networkError = new Error('Backend server is not available. Using mock data.');
      networkError.isNetworkError = true;
      networkError.code = error.code || 'NETWORK_ERROR';
      // Don't show error toast for network errors in development
      if (import.meta.env.DEV) {
        console.log('Backend not available - using mock data');
      }
      return Promise.reject(networkError);
    }
    
    if (error.response?.status === 401) {
      // Token expired or invalid
      localStorage.removeItem('authToken');
      localStorage.removeItem('userId');
      localStorage.removeItem('userEmail');
      localStorage.removeItem('userRole');
      // Redirect to login page
      if (window.location.pathname !== '/login' && window.location.pathname !== '/signup') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default api;

