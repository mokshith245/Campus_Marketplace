export const API_BASE_URL = import.meta.env.VITE_API_URL || '/api';
export const TENANT_ID = import.meta.env.VITE_TENANT_ID || 'sjsu';
export const CAMPUS_EMAIL_DOMAIN = import.meta.env.VITE_CAMPUS_EMAIL_DOMAIN || '@sjsu.edu';

export const USER_ROLES = {
  STUDENT: 'STUDENT',
  ADMIN: 'ADMIN'
};

export const USER_STATUS = {
  PENDING: 'PENDING',
  ACTIVE: 'ACTIVE',
  SUSPENDED: 'SUSPENDED',
  BANNED: 'BANNED'
};

