import api from './api';

/**
 * Get all pending listings awaiting approval
 */
export const getPendingListings = async () => {
  try {
    const response = await api.get('/listings/admin/pending');
    // Backend returns paginated response, extract content
    return response.data.content || response.data;
  } catch (error) {
    console.error('Error fetching pending listings:', error);
    throw error;
  }
};

/**
 * Approve a pending listing
 */
export const approveListing = async (listingId) => {
  try {
    const response = await api.post(`/listings/admin/${listingId}/approve`);
    return response.data;
  } catch (error) {
    console.error('Error approving listing:', error);
    throw error;
  }
};

/**
 * Deny/reject a pending listing
 */
export const denyListing = async (listingId, reason = '') => {
  try {
    const response = await api.post(`/listings/admin/${listingId}/reject`, { reason });
    return response.data;
  } catch (error) {
    console.error('Error denying listing:', error);
    throw error;
  }
};

/**
 * Get count of pending listings
 */
export const getPendingListingsCount = async () => {
  try {
    const response = await api.get('/listings/admin/pending');
    const data = response.data;
    // Handle paginated response
    const listings = data.content || data;
    return listings.length;
  } catch (error) {
    console.error('Error fetching pending listings count:', error);
    return 0;
  }
};

/**
 * Get admin statistics (total users and listings)
 */
export const getAdminStatistics = async () => {
  try {
    console.log('Fetching admin statistics...');
    const [usersResponse, listingsResponse] = await Promise.all([
      api.get('/users?page=0&size=1'), // Get just 1 user to get totalElements
      api.get('/listings?page=0&size=1') // Get just 1 listing to get totalElements
    ]);

    console.log('Users response:', usersResponse.data);
    console.log('Listings response:', listingsResponse.data);

    const totalUsers = usersResponse.data.totalElements || 0;
    const totalListings = listingsResponse.data.totalElements || 0;

    console.log('Total users:', totalUsers, 'Total listings:', totalListings);

    return {
      totalUsers,
      totalListings
    };
  } catch (error) {
    console.error('Error fetching admin statistics:', error);
    console.error('Error details:', error.response?.data || error.message);
    throw error; // Throw instead of returning 0 so we can see the error
  }
};

