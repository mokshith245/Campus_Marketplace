import React, { createContext, useState, useContext, useEffect } from 'react';
import { useDispatch } from 'react-redux';
import * as authService from '../services/authService';
import { fetchUserFavorites } from '../store/slices/favoritesSlice';

const AuthContext = createContext(null);

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const dispatch = useDispatch();

  // Load user from localStorage on mount
  useEffect(() => {
    const token = localStorage.getItem('authToken');
    const userId = localStorage.getItem('userId');
    const email = localStorage.getItem('userEmail');
    const role = localStorage.getItem('userRole');
    const firstName = localStorage.getItem('userFirstName');
    const lastName = localStorage.getItem('userLastName');
    const emailVerified = localStorage.getItem('userEmailVerified') === 'true';

    if (token && userId && email) {
      setUser({
        userId: parseInt(userId),
        email,
        role,
        token,
        firstName: firstName || 'User',
        lastName: lastName || '',
        emailVerified: emailVerified,
        status: 'ACTIVE'
      });
      
      // Load user's favorites
      dispatch(fetchUserFavorites({ page: 0, size: 100 }));
    }
    setLoading(false);
  }, [dispatch]);

  const login = async (email, password) => {
    try {
      const response = await authService.login(email, password);
      
      // Store token and user info in localStorage
      localStorage.setItem('authToken', response.token);
      localStorage.setItem('userId', response.userId.toString());
      localStorage.setItem('userEmail', response.email);
      localStorage.setItem('userRole', response.role);
      localStorage.setItem('userFirstName', response.firstName);
      localStorage.setItem('userLastName', response.lastName || '');
      localStorage.setItem('userEmailVerified', response.emailVerified ? 'true' : 'false');
      
      setUser({
        userId: response.userId,
        email: response.email,
        firstName: response.firstName,
        lastName: response.lastName || '',
        role: response.role,
        status: response.status,
        emailVerified: response.emailVerified,
        token: response.token
      });

      // Load user's favorites after login
      dispatch(fetchUserFavorites({ page: 0, size: 100 }));

      return response;
    } catch (error) {
      throw error;
    }
  };

  const register = async (userData) => {
    try {
      const response = await authService.register(userData);
      
      // Store token and user info in localStorage
      localStorage.setItem('authToken', response.token);
      localStorage.setItem('userId', response.userId.toString());
      localStorage.setItem('userEmail', response.email);
      localStorage.setItem('userRole', response.role);
      if (response.firstName) localStorage.setItem('userFirstName', response.firstName);
      if (response.lastName) localStorage.setItem('userLastName', response.lastName);
      localStorage.setItem('userEmailVerified', response.emailVerified ? 'true' : 'false');
      
      setUser({
        userId: response.userId,
        email: response.email,
        firstName: response.firstName,
        lastName: response.lastName || '',
        role: response.role,
        status: response.status,
        emailVerified: response.emailVerified,
        token: response.token
      });

      // Load user's favorites after registration (will be empty initially)
      dispatch(fetchUserFavorites({ page: 0, size: 100 }));

      return response;
    } catch (error) {
      throw error;
    }
  };

  const logout = async () => {
    try {
      await authService.logout();
    } catch (error) {
      console.error('Logout error:', error);
    } finally {
      // Clear local storage
      localStorage.removeItem('authToken');
      localStorage.removeItem('userId');
      localStorage.removeItem('userEmail');
      localStorage.removeItem('userRole');
      localStorage.removeItem('userFirstName');
      localStorage.removeItem('userLastName');
      localStorage.removeItem('userEmailVerified');
      
      setUser(null);
    }
  };

  const verifyEmail = async (token) => {
    try {
      const response = await authService.verifyEmail(token);
      if (user) {
        setUser({ ...user, emailVerified: true });
        localStorage.setItem('userEmailVerified', 'true');
      }
      return response;
    } catch (error) {
      throw error;
    }
  };

  const updateUser = (userData) => {
    setUser({ ...user, ...userData });
  };

  const isAuthenticated = () => {
    return !!user && !!localStorage.getItem('authToken');
  };

  const mockLogin = () => {
    // Create mock user data for development/testing without backend
    const mockUser = {
      userId: 1,
      email: 'dev@university.edu',
      firstName: 'Dev',
      lastName: 'User',
      role: 'STUDENT',
      emailVerified: true,
      status: 'ACTIVE',
      token: 'mock-token-' + Date.now()
    };

    // Store in localStorage
    localStorage.setItem('authToken', mockUser.token);
    localStorage.setItem('userId', mockUser.userId.toString());
    localStorage.setItem('userEmail', mockUser.email);
    localStorage.setItem('userRole', mockUser.role);
    localStorage.setItem('userFirstName', mockUser.firstName);
    localStorage.setItem('userLastName', mockUser.lastName);

    // Update state
    setUser(mockUser);
    
    return mockUser;
  };

  const mockAdminLogin = () => {
    // Create mock admin user data for development/testing without backend
    const mockAdmin = {
      userId: 999,
      email: 'admin@university.edu',
      firstName: 'Admin',
      lastName: 'User',
      role: 'ADMIN',
      emailVerified: true,
      status: 'ACTIVE',
      token: 'mock-admin-token-' + Date.now()
    };

    // Store in localStorage
    localStorage.setItem('authToken', mockAdmin.token);
    localStorage.setItem('userId', mockAdmin.userId.toString());
    localStorage.setItem('userEmail', mockAdmin.email);
    localStorage.setItem('userRole', mockAdmin.role);
    localStorage.setItem('userFirstName', mockAdmin.firstName);
    localStorage.setItem('userLastName', mockAdmin.lastName);

    // Update state
    setUser(mockAdmin);
    
    return mockAdmin;
  };

  const value = {
    user,
    loading,
    login,
    register,
    logout,
    verifyEmail,
    updateUser,
    isAuthenticated,
    mockLogin,
    mockAdminLogin
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

