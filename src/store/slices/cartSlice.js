import { createSlice } from '@reduxjs/toolkit';

// Load cart from localStorage
const loadCartFromStorage = () => {
  try {
    const savedCart = localStorage.getItem('cart');
    return savedCart ? JSON.parse(savedCart) : [];
  } catch (error) {
    console.error('Error loading cart from localStorage:', error);
    return [];
  }
};

// Save cart to localStorage
const saveCartToStorage = (cart) => {
  try {
    localStorage.setItem('cart', JSON.stringify(cart));
  } catch (error) {
    console.error('Error saving cart to localStorage:', error);
  }
};

const initialState = {
  items: loadCartFromStorage(), // Array of listing objects
};

const cartSlice = createSlice({
  name: 'cart',
  initialState,
  reducers: {
    addToCart: (state, action) => {
      const listing = action.payload;
      
      // Prevent adding sold items to cart
      if (listing.status === 'SOLD') {
        console.warn('Cannot add sold item to cart:', listing.id);
        return;
      }
      
      // Check if item already exists in cart
      const existingItem = state.items.find(item => item.id === listing.id);
      
      if (!existingItem) {
        state.items.push(listing);
        saveCartToStorage(state.items);
      }
    },
    removeFromCart: (state, action) => {
      const listingId = action.payload;
      state.items = state.items.filter(item => item.id !== listingId);
      saveCartToStorage(state.items);
    },
    clearCart: (state) => {
      state.items = [];
      saveCartToStorage([]);
    },
    updateCartItem: (state, action) => {
      const { listingId, updates } = action.payload;
      const item = state.items.find(item => item.id === listingId);
      if (item) {
        Object.assign(item, updates);
        saveCartToStorage(state.items);
      }
    },
  },
});

export const { addToCart, removeFromCart, clearCart, updateCartItem } = cartSlice.actions;

// Selectors
export const selectCartItems = (state) => state.cart.items;
export const selectCartItemCount = (state) => state.cart.items.length;
export const selectIsInCart = (state, listingId) => 
  state.cart.items.some(item => item.id === listingId);
export const selectCartTotal = (state) => 
  state.cart.items.reduce((total, item) => total + (item.price || 0), 0);

export default cartSlice.reducer;

