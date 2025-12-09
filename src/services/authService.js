import api from './api';

/**
 * Authentication service for Campus Marketplace
 * Handles login, register, password reset, email verification
 */

/**
 * Login function
 * @param {string} email - User email
 * @param {string} password - User password
 * @returns {Promise<object>} - Auth response with token and user data
 */
export const login = async (email, password) => {
  const response = await api.post('/auth/login', { email, password });
  return response.data;
};


/**
 * Register function
 * @param {object} userData - User registration data
 * @param {string} userData.email - User email
 * @param {string} userData.password - User password
 * @param {string} userData.firstName - User first name
 * @param {string} userData.lastName - User last name (optional)
 * @param {string} userData.phone - User phone number (optional)
 * @returns {Promise<object>} - Auth response with token and user data
 */
export const register = async (userData) => {
  const response = await api.post('/auth/register', userData);
  return response.data;
};

/**
 * Request password reset email
 * @param {string} email - User email address
 * @returns {Promise<object>} - Success message
 */
export const forgotPassword = async (email) => {
  const response = await api.post('/auth/forgot-password', { email });
  return response.data;
};

/**
 * Reset password using token
 * @param {string} token - Reset token from email
 * @param {string} newPassword - New password
 * @returns {Promise<object>} - Success message
 */
export const resetPassword = async (token, newPassword) => {
  const response = await api.post('/auth/reset-password', { token, newPassword });
  return response.data;
};

/**
 * Verify email address using token
 * @param {string} token - Verification token from email
 * @returns {Promise<object>} - Success message
 */
export const verifyEmail = async (token) => {
  const response = await api.get(`/auth/verify-email?token=${encodeURIComponent(token)}`);
  return response.data;
};

/**
 * Resend verification email
 * @param {string} email - User email address
 * @returns {Promise<object>} - Success message
 */
export const resendVerification = async (email) => {
  const response = await api.post(`/auth/resend-verification?email=${encodeURIComponent(email)}`);
  return response.data;
};

/**
 * Logout function
 * @returns {Promise<object>} - Success message
 */
export const logout = async () => {
  const response = await api.post('/auth/logout');
  return response.data;
};


