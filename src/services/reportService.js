import api from './api';

/**
 * Report a listing
 * @param {number} listingId - The ID of the listing to report
 * @param {string} reason - The reason for reporting
 * @param {string} description - Additional details about the report
 */
export const reportListing = async (listingId, reason, description) => {
  try {
    const response = await api.post('/reports', {
      listingId,
      reason,
      description
    });
    return response.data;
  } catch (error) {
    console.error('Error reporting listing:', error);
    throw error;
  }
};

/**
 * Get all reports (Admin only)
 * @param {number} page - Page number
 * @param {number} size - Page size
 */
export const getAllReports = async (page = 0, size = 20) => {
  try {
    const response = await api.get('/reports', {
      params: { page, size }
    });
    return response.data;
  } catch (error) {
    console.error('Error fetching reports:', error);
    throw error;
  }
};

/**
 * Get pending reports (Admin only)
 */
export const getPendingReports = async () => {
  try {
    const response = await api.get('/reports/pending');
    return response.data;
  } catch (error) {
    console.error('Error fetching pending reports:', error);
    throw error;
  }
};

/**
 * Get report by ID (Admin only)
 * @param {number} reportId - The ID of the report
 */
export const getReportById = async (reportId) => {
  try {
    const response = await api.get(`/reports/${reportId}`);
    return response.data;
  } catch (error) {
    console.error('Error fetching report:', error);
    throw error;
  }
};

/**
 * Resolve a report and take action (Admin only)
 * @param {number} reportId - The ID of the report
 * @param {string} action - Action to take (DELETE_LISTING, WARNING, SUSPEND_USER)
 * @param {string} adminNotes - Admin notes
 */
export const resolveReport = async (reportId, action, adminNotes) => {
  try {
    const response = await api.put(`/reports/${reportId}/resolve`, {
      action,
      adminNotes
    });
    return response.data;
  } catch (error) {
    console.error('Error resolving report:', error);
    throw error;
  }
};

/**
 * Reject a report (Admin only)
 * @param {number} reportId - The ID of the report
 * @param {string} adminNotes - Reason for rejection
 */
export const rejectReport = async (reportId, adminNotes) => {
  try {
    const response = await api.put(`/reports/${reportId}/reject`, {
      adminNotes
    });
    return response.data;
  } catch (error) {
    console.error('Error rejecting report:', error);
    throw error;
  }
};

/**
 * Take action on a reported listing (Admin only)
 * @param {number} reportId - The ID of the report
 * @param {string} action - Action to take (DELETE_LISTING, WARNING, SUSPEND_USER)
 * @param {string} adminNotes - Admin notes
 */
export const takeActionOnReport = async (reportId, action, adminNotes) => {
  try {
    const response = await api.post(`/reports/${reportId}/take-action`, {
      action,
      adminNotes
    });
    return response.data;
  } catch (error) {
    console.error('Error taking action on report:', error);
    throw error;
  }
};
