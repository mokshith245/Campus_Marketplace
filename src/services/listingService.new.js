import api from './api';

/**
 * Listing service for Campus Marketplace
 * Handles all listing-related API calls
 */

const ENABLE_MOCK = import.meta.env.VITE_ENABLE_MOCK_DATA === 'true';

/**
 * Get all listings with optional filters
 * @param {object} params - Query parameters
 * @param {string} params.category - Category filter
 * @param {number} params.minPrice - Minimum price
 * @param {number} params.maxPrice - Maximum price
 * @param {string} params.status - Listing status (ACTIVE, SOLD, EXPIRED)
 * @param {number} params.page - Page number (default: 0)
 * @param {number} params.size - Page size (default: 20)
 * @param {string} params.sortBy - Sort field
 * @param {string} params.sortDirection - Sort direction (asc/desc)
 * @returns {Promise<object>} - Paginated listings response
 */
export const getAllListings = async (params = {}) => {
  if (ENABLE_MOCK) {
    await new Promise(resolve => setTimeout(resolve, 300));
    const allListings = JSON.parse(localStorage.getItem('allListings') || '[]');
    return allListings;
  }

  try {
    const response = await api.get('/api/listings', { params });
    return response.data;
  } catch (error) {
    if (error.isNetworkError) {
      console.warn('Backend unavailable, using localStorage data');
      await new Promise(resolve => setTimeout(resolve, 300));
      const allListings = JSON.parse(localStorage.getItem('allListings') || '[]');
      return allListings;
    }
    throw error;
  }
};

/**
 * Get all listings for the current user
 * @returns {Promise<array>} - Array of user's listings
 */
export const getMyListings = async () => {
  if (ENABLE_MOCK) {
    await new Promise(resolve => setTimeout(resolve, 300));
    let myListings = JSON.parse(localStorage.getItem('myListings') || '[]');
    const allListings = JSON.parse(localStorage.getItem('allListings') || '[]');
    const combinedListings = [...myListings, ...allListings];
    return Array.from(new Map(combinedListings.map(l => [l.id, l])).values());
  }

  try {
    const response = await api.get('/api/listings/my-listings');
    return response.data;
  } catch (error) {
    if (error.isNetworkError) {
      console.warn('Backend unavailable, using localStorage data');
      await new Promise(resolve => setTimeout(resolve, 300));
      let myListings = JSON.parse(localStorage.getItem('myListings') || '[]');
      const allListings = JSON.parse(localStorage.getItem('allListings') || '[]');
      const combinedListings = [...myListings, ...allListings];
      return Array.from(new Map(combinedListings.map(l => [l.id, l])).values());
    }
    throw error;
  }
};

/**
 * Get a single listing by ID
 * @param {number} listingId - Listing ID
 * @returns {Promise<object>} - Listing details
 */
export const getListingById = async (listingId) => {
  if (ENABLE_MOCK) {
    await new Promise(resolve => setTimeout(resolve, 200));
    const allListings = JSON.parse(localStorage.getItem('allListings') || '[]');
    const myListings = JSON.parse(localStorage.getItem('myListings') || '[]');
    let listing = allListings.find(l => l.id === parseInt(listingId));
    if (!listing) {
      listing = myListings.find(l => l.id === parseInt(listingId));
    }
    return listing || null;
  }

  try {
    const response = await api.get(`/api/listings/${listingId}`);
    return response.data;
  } catch (error) {
    if (error.isNetworkError) {
      console.warn('Backend unavailable, using localStorage data');
      await new Promise(resolve => setTimeout(resolve, 200));
      const allListings = JSON.parse(localStorage.getItem('allListings') || '[]');
      const myListings = JSON.parse(localStorage.getItem('myListings') || '[]');
      let listing = allListings.find(l => l.id === parseInt(listingId));
      if (!listing) {
        listing = myListings.find(l => l.id === parseInt(listingId));
      }
      return listing || null;
    }
    throw error;
  }
};

/**
 * Create a new listing
 * @param {object} listingData - Listing data
 * @param {string} listingData.title - Listing title
 * @param {string} listingData.description - Listing description
 * @param {number} listingData.price - Listing price
 * @param {string} listingData.categoryId - Category ID
 * @param {string} listingData.condition - Item condition
 * @returns {Promise<object>} - Created listing
 */
export const createListing = async (listingData) => {
  if (ENABLE_MOCK) {
    await new Promise(resolve => setTimeout(resolve, 500));
    const newListing = {
      id: Date.now(),
      ...listingData,
      status: 'ACTIVE',
      createdAt: new Date().toISOString(),
      sellerId: parseInt(localStorage.getItem('userId') || '1'),
      images: []
    };
    const myListings = JSON.parse(localStorage.getItem('myListings') || '[]');
    myListings.push(newListing);
    localStorage.setItem('myListings', JSON.stringify(myListings));
    return newListing;
  }

  try {
    const response = await api.post('/api/listings', listingData);
    return response.data;
  } catch (error) {
    if (error.isNetworkError) {
      console.warn('Backend unavailable, saving to localStorage');
      await new Promise(resolve => setTimeout(resolve, 500));
      const newListing = {
        id: Date.now(),
        ...listingData,
        status: 'ACTIVE',
        createdAt: new Date().toISOString(),
        sellerId: parseInt(localStorage.getItem('userId') || '1'),
        images: []
      };
      const myListings = JSON.parse(localStorage.getItem('myListings') || '[]');
      myListings.push(newListing);
      localStorage.setItem('myListings', JSON.stringify(myListings));
      return newListing;
    }
    throw error;
  }
};

/**
 * Update an existing listing
 * @param {number} listingId - Listing ID
 * @param {object} listingData - Updated listing data
 * @returns {Promise<object>} - Updated listing
 */
export const updateListing = async (listingId, listingData) => {
  if (ENABLE_MOCK) {
    await new Promise(resolve => setTimeout(resolve, 500));
    const myListings = JSON.parse(localStorage.getItem('myListings') || '[]');
    const updatedListings = myListings.map(listing =>
      listing.id === parseInt(listingId)
        ? { ...listing, ...listingData, updatedAt: new Date().toISOString() }
        : listing
    );
    localStorage.setItem('myListings', JSON.stringify(updatedListings));
    return updatedListings.find(l => l.id === parseInt(listingId));
  }

  try {
    const response = await api.put(`/api/listings/${listingId}`, listingData);
    return response.data;
  } catch (error) {
    if (error.isNetworkError) {
      console.warn('Backend unavailable, updating localStorage');
      await new Promise(resolve => setTimeout(resolve, 500));
      const myListings = JSON.parse(localStorage.getItem('myListings') || '[]');
      const updatedListings = myListings.map(listing =>
        listing.id === parseInt(listingId)
          ? { ...listing, ...listingData, updatedAt: new Date().toISOString() }
          : listing
      );
      localStorage.setItem('myListings', JSON.stringify(updatedListings));
      return updatedListings.find(l => l.id === parseInt(listingId));
    }
    throw error;
  }
};

/**
 * Delete a listing
 * @param {number} listingId - Listing ID
 * @returns {Promise<object>} - Success message
 */
export const deleteListing = async (listingId) => {
  if (ENABLE_MOCK) {
    await new Promise(resolve => setTimeout(resolve, 500));
    const myListings = JSON.parse(localStorage.getItem('myListings') || '[]');
    const filteredListings = myListings.filter(l => l.id !== parseInt(listingId));
    localStorage.setItem('myListings', JSON.stringify(filteredListings));
    return { success: true, message: 'Listing deleted successfully' };
  }

  try {
    const response = await api.delete(`/api/listings/${listingId}`);
    return response.data;
  } catch (error) {
    if (error.isNetworkError) {
      console.warn('Backend unavailable, deleting from localStorage');
      await new Promise(resolve => setTimeout(resolve, 500));
      const myListings = JSON.parse(localStorage.getItem('myListings') || '[]');
      const filteredListings = myListings.filter(l => l.id !== parseInt(listingId));
      localStorage.setItem('myListings', JSON.stringify(filteredListings));
      return { success: true, message: 'Listing deleted successfully' };
    }
    throw error;
  }
};

/**
 * Upload images for a listing
 * @param {number} listingId - Listing ID
 * @param {FileList} files - Files to upload
 * @returns {Promise<object>} - Upload response with image URLs
 */
export const uploadImages = async (listingId, files) => {
  const formData = new FormData();
  Array.from(files).forEach(file => {
    formData.append('images', file);
  });

  if (ENABLE_MOCK) {
    await new Promise(resolve => setTimeout(resolve, 1000));
    const mockUrls = Array.from(files).map((file, index) => ({
      url: URL.createObjectURL(file),
      thumbnailUrl: URL.createObjectURL(file),
      position: index
    }));
    return { images: mockUrls };
  }

  try {
    const response = await api.post(`/api/listings/${listingId}/images`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
    return response.data;
  } catch (error) {
    if (error.isNetworkError) {
      console.warn('Backend unavailable, using mock image URLs');
      await new Promise(resolve => setTimeout(resolve, 1000));
      const mockUrls = Array.from(files).map((file, index) => ({
        url: URL.createObjectURL(file),
        thumbnailUrl: URL.createObjectURL(file),
        position: index
      }));
      return { images: mockUrls };
    }
    throw error;
  }
};

/**
 * Mark listing as sold
 * @param {number} listingId - Listing ID
 * @returns {Promise<object>} - Updated listing
 */
export const markAsSold = async (listingId) => {
  if (ENABLE_MOCK) {
    await new Promise(resolve => setTimeout(resolve, 300));
    const myListings = JSON.parse(localStorage.getItem('myListings') || '[]');
    const allListings = JSON.parse(localStorage.getItem('allListings') || '[]');
    
    const updatedMyListings = myListings.map(listing =>
      listing.id === parseInt(listingId)
        ? { ...listing, status: 'SOLD' }
        : listing
    );
    localStorage.setItem('myListings', JSON.stringify(updatedMyListings));
    
    const updatedAllListings = allListings.map(listing =>
      listing.id === parseInt(listingId)
        ? { ...listing, status: 'SOLD' }
        : listing
    );
    localStorage.setItem('allListings', JSON.stringify(updatedAllListings));
    
    return { success: true, listingId, status: 'SOLD' };
  }

  try {
    const response = await api.post(`/api/listings/${listingId}/sold`);
    return response.data;
  } catch (error) {
    if (error.isNetworkError) {
      console.warn('Backend unavailable, updating localStorage');
      await new Promise(resolve => setTimeout(resolve, 300));
      const myListings = JSON.parse(localStorage.getItem('myListings') || '[]');
      const allListings = JSON.parse(localStorage.getItem('allListings') || '[]');
      
      const updatedMyListings = myListings.map(listing =>
        listing.id === parseInt(listingId)
          ? { ...listing, status: 'SOLD' }
          : listing
      );
      localStorage.setItem('myListings', JSON.stringify(updatedMyListings));
      
      const updatedAllListings = allListings.map(listing =>
        listing.id === parseInt(listingId)
          ? { ...listing, status: 'SOLD' }
          : listing
      );
      localStorage.setItem('allListings', JSON.stringify(updatedAllListings));
      
      return { success: true, listingId, status: 'SOLD' };
    }
    throw error;
  }
};

/**
 * Update listing status (generic)
 * @param {number} listingId - Listing ID
 * @param {string} status - New status (ACTIVE, SOLD, EXPIRED)
 * @returns {Promise<object>} - Updated listing
 */
export const updateListingStatus = async (listingId, status) => {
  if (status === 'SOLD') {
    return markAsSold(listingId);
  }

  if (ENABLE_MOCK) {
    await new Promise(resolve => setTimeout(resolve, 300));
    const myListings = JSON.parse(localStorage.getItem('myListings') || '[]');
    const allListings = JSON.parse(localStorage.getItem('allListings') || '[]');
    
    const updatedMyListings = myListings.map(listing =>
      listing.id === parseInt(listingId)
        ? { ...listing, status }
        : listing
    );
    localStorage.setItem('myListings', JSON.stringify(updatedMyListings));
    
    const updatedAllListings = allListings.map(listing =>
      listing.id === parseInt(listingId)
        ? { ...listing, status }
        : listing
    );
    localStorage.setItem('allListings', JSON.stringify(updatedAllListings));
    
    return { success: true, listingId, status };
  }

  try {
    const response = await api.put(`/api/listings/${listingId}`, { status });
    return response.data;
  } catch (error) {
    if (error.isNetworkError) {
      console.warn('Backend unavailable, updating localStorage');
      await new Promise(resolve => setTimeout(resolve, 300));
      const myListings = JSON.parse(localStorage.getItem('myListings') || '[]');
      const allListings = JSON.parse(localStorage.getItem('allListings') || '[]');
      
      const updatedMyListings = myListings.map(listing =>
        listing.id === parseInt(listingId)
          ? { ...listing, status }
          : listing
      );
      localStorage.setItem('myListings', JSON.stringify(updatedMyListings));
      
      const updatedAllListings = allListings.map(listing =>
        listing.id === parseInt(listingId)
          ? { ...listing, status }
          : listing
      );
      localStorage.setItem('allListings', JSON.stringify(updatedAllListings));
      
      return { success: true, listingId, status };
    }
    throw error;
  }
};
