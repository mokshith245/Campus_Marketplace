import React, { useState } from 'react';
import {
  TextField,
  Button,
  Box,
  Link,
  InputAdornment,
  IconButton
} from '@mui/material';
import { Visibility, VisibilityOff } from '@mui/icons-material';
import { useAuth } from '../../hooks/useAuth';
import { validateCampusEmail } from '../../utils/validation';
import { toast } from 'react-toastify';
import { useNavigate } from 'react-router-dom';

const LoginForm = () => {
  const navigate = useNavigate();
  const { login } = useAuth();
  const [loading, setLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);
  const [errors, setErrors] = useState({});
  
  const [formData, setFormData] = useState({
    email: '',
    password: ''
  });

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
    
    // Clear error for this field
    if (errors[name]) {
      setErrors(prev => ({
        ...prev,
        [name]: ''
      }));
    }
  };

  const validateForm = () => {
    const newErrors = {};

    if (!formData.email) {
      newErrors.email = 'Email is required';
    } else if (!validateCampusEmail(formData.email)) {
      newErrors.email = 'Email must be a campus email (@sjsu.edu)';
    }

    if (!formData.password) {
      newErrors.password = 'Password is required';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!validateForm()) {
      return;
    }

    setLoading(true);
    try {
      const response = await login(formData.email, formData.password);
      
      // Check email verification status
      if (!response.emailVerified) {
        toast.warning('Please verify your email address');
        navigate('/verify-email-pending', { state: { email: formData.email } });
        return;
      }
      
      // Check account status
      if (response.status === 'SUSPENDED') {
        toast.error('Your account has been suspended');
        return;
      }
      
      if (response.status === 'BANNED') {
        toast.error('Your account has been banned');
        return;
      }
      
      // Token is already stored by AuthContext.login()
      // Successful login
      toast.success('Login successful!');
      navigate('/');
    } catch (error) {
      let errorMessage = 'Login failed. Please try again.';
      
      // Check if it's a network error (backend not available)
      if (error.isNetworkError || error.code === 'NETWORK_ERROR' || error.message === 'Network Error' || error.code === 'ECONNREFUSED') {
        errorMessage = 'Backend server is not running. Please contact your backend team or try again later.';
        toast.error(errorMessage);
        return; // Don't continue processing
      }
      
      if (error.response?.status === 401) {
        errorMessage = error.response.data.message || 'Invalid email or password';
      } else if (error.response?.status === 400) {
        errorMessage = error.response.data.message || 'Invalid request';
      }
      
      toast.error(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box component="form" onSubmit={handleSubmit} sx={{ mt: 2 }}>
      <TextField
        fullWidth
        label="Email"
        name="email"
        type="email"
        value={formData.email}
        onChange={handleChange}
        error={!!errors.email}
        helperText={errors.email}
        margin="normal"
        required
        autoComplete="email"
        autoFocus
      />

      <TextField
        fullWidth
        label="Password"
        name="password"
        type={showPassword ? 'text' : 'password'}
        value={formData.password}
        onChange={handleChange}
        error={!!errors.password}
        helperText={errors.password}
        margin="normal"
        required
        autoComplete="current-password"
        InputProps={{
          endAdornment: (
            <InputAdornment position="end">
              <IconButton
                onClick={() => setShowPassword(!showPassword)}
                edge="end"
              >
                {showPassword ? <VisibilityOff /> : <Visibility />}
              </IconButton>
            </InputAdornment>
          )
        }}
      />

      <Box sx={{ display: 'flex', justifyContent: 'flex-end', mt: 1 }}>
        <Link
          component="button"
          type="button"
          variant="body2"
          onClick={() => navigate('/forgot-password')}
          sx={{ textDecoration: 'none' }}
        >
          Forgot password?
        </Link>
      </Box>

      <Button
        type="submit"
        fullWidth
        variant="contained"
        sx={{ mt: 3, mb: 2, py: 1.5 }}
        disabled={loading}
      >
        {loading ? 'Logging in...' : 'Login'}
      </Button>
    </Box>
  );
};

export default LoginForm;
