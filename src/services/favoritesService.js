import api from './api';

const FAVORITES_BASE_URL = '/favorites';

export const favoritesService = {
  /**
   * Get all favorited listings for the current user
   * @param {number} page - Page number (default: 0)
   * @param {number} size - Page size (default: 20)
   * @returns {Promise} - PageResponse with favorites
   */
  getUserFavorites: async (page = 0, size = 20) => {
    const response = await api.get(FAVORITES_BASE_URL, {
      params: { page, size }
    });
    return response.data;
  },

  /**
   * Add a listing to favorites
   * @param {number} listingId - ID of the listing to favorite
   * @returns {Promise} - FavoriteResponse
   */
  addFavorite: async (listingId) => {
    const response = await api.post(`${FAVORITES_BASE_URL}/${listingId}`);
    return response.data;
  },

  /**
   * Remove a listing from favorites
   * @param {number} listingId - ID of the listing to unfavorite
   * @returns {Promise} - Success message
   */
  removeFavorite: async (listingId) => {
    const response = await api.delete(`${FAVORITES_BASE_URL}/${listingId}`);
    return response.data;
  },

  /**
   * Check if a listing is favorited
   * @param {number} listingId - ID of the listing to check
   * @returns {Promise<boolean>} - Whether the listing is favorited
   */
  checkFavorite: async (listingId) => {
    const response = await api.get(`${FAVORITES_BASE_URL}/check/${listingId}`);
    return response.data.isFavorited;
  }
};

export default favoritesService;
