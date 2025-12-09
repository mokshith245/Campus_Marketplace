import { CAMPUS_EMAIL_DOMAIN } from './constants';

/**
 * Validate if email is a campus email
 * @param {string} email - Email address to validate
 * @returns {boolean} - True if email ends with campus domain
 */
export const validateCampusEmail = (email) => {
  if (!email) return false;
  return email.toLowerCase().endsWith(CAMPUS_EMAIL_DOMAIN.toLowerCase());
};

/**
 * Validate password strength
 * Requirements:
 * - Minimum 8 characters
 * - At least one digit (0-9)
 * - At least one lowercase letter (a-z)
 * - At least one uppercase letter (A-Z)
 * - At least one special character: @, #, $, %, ^, &, +, =
 * 
 * @param {string} password - Password to validate
 * @returns {object} - { isValid: boolean, errors: string[] }
 */
export const validatePassword = (password) => {
  const errors = [];
  
  if (!password || password.length < 8) {
    errors.push('Password must be at least 8 characters long');
  }
  
  if (password && !/\d/.test(password)) {
    errors.push('Password must contain at least one digit (0-9)');
  }
  
  if (password && !/[a-z]/.test(password)) {
    errors.push('Password must contain at least one lowercase letter');
  }
  
  if (password && !/[A-Z]/.test(password)) {
    errors.push('Password must contain at least one uppercase letter');
  }
  
  if (password && !/[@#$%^&+=]/.test(password)) {
    errors.push('Password must contain at least one special character (@, #, $, %, ^, &, +, =)');
  }
  
  return {
    isValid: errors.length === 0,
    errors
  };
};

/**
 * Validate phone number (optional, basic validation)
 * @param {string} phone - Phone number to validate
 * @returns {boolean} - True if phone is valid format
 */
export const validatePhone = (phone) => {
  if (!phone) return true; // Phone is optional
  // Basic validation: should start with + and have digits
  return /^\+?[1-9]\d{1,14}$/.test(phone.replace(/\s/g, ''));
};

/**
 * Get password strength indicator
 * @param {string} password - Password to check
 * @returns {string} - 'weak', 'medium', or 'strong'
 */
export const getPasswordStrength = (password) => {
  if (!password) return 'weak';
  
  let strength = 0;
  
  if (password.length >= 8) strength++;
  if (/\d/.test(password)) strength++;
  if (/[a-z]/.test(password)) strength++;
  if (/[A-Z]/.test(password)) strength++;
  if (/[@#$%^&+=]/.test(password)) strength++;
  
  if (strength <= 2) return 'weak';
  if (strength <= 4) return 'medium';
  return 'strong';
};

