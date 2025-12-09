import api from './api';

/**
 * Get all listings for the current user
 * @param {number} userId - Optional user ID to filter listings (if not provided, will filter by logged-in user)
 */
export const getMyListings = async (userId = null) => {
  try {
    const response = await api.get('/listings/my-listings');
    // Handle paginated response
    return response.data.content || response.data;
  } catch (error) {
    console.error('Error fetching my listings:', error);
    throw error;
  }
};


/**
 * Get a single listing by ID
 */
export const getListingById = async (listingId) => {
  try {
    const response = await api.get(`/listings/${listingId}`);
    return response.data;
  } catch (error) {
    console.error('Error fetching listing:', error);
    throw error;
  }
};

/**
 * Update listing status
 */
export const updateListingStatus = async (listingId, status) => {
  try {
    const response = await api.put(`/listings/${listingId}/status`, { status });
    return response.data;
  } catch (error) {
    console.error('Error updating listing status:', error);
    throw error;
  }
};

/**
 * Mark a listing as sold
 * @param {number} listingId - The ID of the listing to mark as sold
 * @returns {Promise<Object>} Response with success status and listing data
 */
export const markListingAsSold = async (listingId) => {
  try {
    const response = await api.post(`/listings/${listingId}/sold`);
    return response.data;
  } catch (error) {
    console.error('Error marking listing as sold:', error);
    throw error;
  }
};

/**
 * Create a new listing
 * @param {Object} listingData - Listing data to create
 * @returns {Promise<Object>} Created listing data
 */
export const createListing = async (listingData) => {
  try {
    const response = await api.post('/listings', listingData);
    return response.data;
  } catch (error) {
    console.error('Error creating listing:', error);
    throw error;
  }
};

/**
 * Upload images for a listing
 * @param {number} listingId - The ID of the listing
 * @param {Array<File>} files - Array of image files to upload
 * @returns {Promise<Object>} Updated listing data
 */
export const uploadListingImages = async (listingId, files) => {
  try {
    const formData = new FormData();
    files.forEach((file) => {
      formData.append('files', file);
    });

    // Don't set Content-Type header - let browser set it with boundary
    const response = await api.post(`/listings/${listingId}/images`, formData);
    return response.data;
  } catch (error) {
    console.error('Error uploading listing images:', error);
    throw error;
  }
};

/**
 * Update a listing
 * @param {number} listingId - The ID of the listing to update
 * @param {Object} listingData - Updated listing data
 * @returns {Promise<Object>} Updated listing data
 */
export const updateListing = async (listingId, listingData) => {
  try {
    const response = await api.put(`/listings/${listingId}`, listingData);
    return response.data;
  } catch (error) {
    console.error('Error updating listing:', error);
    throw error;
  }
};

/**
 * Delete a listing
 * @param {number} listingId - The ID of the listing to delete
 * @returns {Promise<Object>} Response with success message
 */
export const deleteListing = async (listingId) => {
  try {
    const response = await api.delete(`/listings/${listingId}`);
    return response.data;
  } catch (error) {
    console.error('Error deleting listing:', error);
    throw error;
  }
};
