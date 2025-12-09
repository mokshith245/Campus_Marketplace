import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import favoritesService from '../../services/favoritesService';

const initialState = {
  favorites: [], // Array of listing IDs
  favoritesData: [], // Array of favorite objects with full data
  loading: false,
  error: null,
};

// Async thunks
export const fetchUserFavorites = createAsyncThunk(
  'favorites/fetchUserFavorites',
  async ({ page = 0, size = 100 }, { rejectWithValue }) => {
    try {
      const response = await favoritesService.getUserFavorites(page, size);
      return response.content || [];
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch favorites');
    }
  }
);

export const toggleFavoriteAsync = createAsyncThunk(
  'favorites/toggleFavorite',
  async (listingId, { getState, rejectWithValue }) => {
    try {
      const isFavorited = getState().favorites.favorites.includes(listingId);
      
      if (isFavorited) {
        await favoritesService.removeFavorite(listingId);
        return { listingId, action: 'removed' };
      } else {
        const response = await favoritesService.addFavorite(listingId);
        return { listingId, action: 'added', data: response };
      }
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to toggle favorite');
    }
  }
);

const favoritesSlice = createSlice({
  name: 'favorites',
  initialState,
  reducers: {
    clearFavorites: (state) => {
      state.favorites = [];
      state.favoritesData = [];
      state.error = null;
    },
    // Optimistic local update
    addFavoriteOptimistic: (state, action) => {
      const listingId = action.payload;
      if (!state.favorites.includes(listingId)) {
        state.favorites.push(listingId);
      }
    },
    removeFavoriteOptimistic: (state, action) => {
      const listingId = action.payload;
      state.favorites = state.favorites.filter(id => id !== listingId);
      state.favoritesData = state.favoritesData.filter(fav => fav.listingId !== listingId);
    },
  },
  extraReducers: (builder) => {
    builder
      // Fetch favorites
      .addCase(fetchUserFavorites.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchUserFavorites.fulfilled, (state, action) => {
        state.loading = false;
        state.favoritesData = action.payload;
        state.favorites = action.payload.map(fav => fav.listingId);
      })
      .addCase(fetchUserFavorites.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      // Toggle favorite
      .addCase(toggleFavoriteAsync.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(toggleFavoriteAsync.fulfilled, (state, action) => {
        state.loading = false;
        const { listingId, action: actionType, data } = action.payload;
        
        if (actionType === 'added') {
          if (!state.favorites.includes(listingId)) {
            state.favorites.push(listingId);
          }
          if (data) {
            state.favoritesData.push(data);
          }
        } else {
          state.favorites = state.favorites.filter(id => id !== listingId);
          state.favoritesData = state.favoritesData.filter(fav => fav.listingId !== listingId);
        }
      })
      .addCase(toggleFavoriteAsync.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      });
  },
});

export const { clearFavorites, addFavoriteOptimistic, removeFavoriteOptimistic } = favoritesSlice.actions;

// Selectors
export const selectFavorites = (state) => state.favorites.favorites;
export const selectFavoritesData = (state) => state.favorites.favoritesData;
export const selectIsFavorite = (state, listingId) => state.favorites.favorites.includes(listingId);
export const selectFavoritesLoading = (state) => state.favorites.loading;
export const selectFavoritesError = (state) => state.favorites.error;

export default favoritesSlice.reducer;

