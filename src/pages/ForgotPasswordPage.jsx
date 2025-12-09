import React, { useState } from 'react';
import { Box, Container, Paper, Typography, TextField, Button, Link, Alert } from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { Email } from '@mui/icons-material';
import { toast } from 'react-toastify';
import { validateCampusEmail } from '../utils/validation';
import * as authService from '../services/authService';

const ForgotPasswordPage = () => {
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    // Validate email
    if (!email) {
      setError('Email is required');
      return;
    }

    if (!validateCampusEmail(email)) {
      setError('Email must be a campus email (@sjsu.edu)');
      return;
    }

    setLoading(true);
    try {
      await authService.forgotPassword(email);
      setSuccess(true);
      toast.success('Password reset email sent! Please check your inbox.');
    } catch (error) {
      let errorMessage = 'Failed to send password reset email. Please try again.';
      
      // Check if it's a network error (backend not available)
      if (error.isNetworkError || error.code === 'NETWORK_ERROR' || error.message === 'Network Error' || error.code === 'ECONNREFUSED') {
        errorMessage = 'Backend server is not running. Please contact your backend team or try again later.';
        toast.error(errorMessage);
        setError(errorMessage);
        return;
      }
      
      if (error.response?.status === 404) {
        errorMessage = 'Email not found. Please check your email address.';
      } else if (error.response?.status === 400) {
        errorMessage = error.response.data.message || 'Invalid request';
      }
      
      setError(errorMessage);
      toast.error(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box
      sx={{
        minHeight: '100vh',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        backgroundColor: '#367588',
        py: 4
      }}
    >
      <Container maxWidth="sm">
        <Paper
          elevation={3}
          sx={{
            padding: 4,
            borderRadius: 2
          }}
        >
          <Typography variant="h4" component="h1" gutterBottom align="center" sx={{ mb: 3 }}>
            Campus Marketplace
          </Typography>
          <Typography variant="h6" component="h2" gutterBottom align="center" sx={{ mb: 3 }}>
            Forgot Password
          </Typography>

          {success ? (
            <Box sx={{ textAlign: 'center' }}>
              <Email sx={{ fontSize: 64, color: 'primary.main', mb: 2, mx: 'auto' }} />
              <Alert severity="success" sx={{ mb: 3 }}>
                Password reset email sent! Please check your inbox and follow the instructions to reset your password.
              </Alert>
              <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
                If you don't see the email, please check your spam folder or try again.
              </Typography>
              <Button
                variant="outlined"
                onClick={() => navigate('/login')}
                fullWidth
              >
                Back to Login
              </Button>
            </Box>
          ) : (
            <>
              <Typography variant="body2" color="text.secondary" sx={{ mb: 3, textAlign: 'center' }}>
                Enter your email address and we'll send you a link to reset your password.
              </Typography>

              <Box component="form" onSubmit={handleSubmit}>
                <TextField
                  fullWidth
                  label="Email"
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  error={!!error}
                  helperText={error}
                  margin="normal"
                  required
                  autoComplete="email"
                  autoFocus
                />

                {error && (
                  <Alert severity="error" sx={{ mt: 2 }}>
                    {error}
                  </Alert>
                )}

                <Button
                  type="submit"
                  fullWidth
                  variant="contained"
                  sx={{ mt: 3, mb: 2, py: 1.5 }}
                  disabled={loading}
                >
                  {loading ? 'Sending...' : 'Send Reset Link'}
                </Button>
              </Box>

              <Box sx={{ textAlign: 'center', mt: 2 }}>
                <Typography variant="body2">
                  Remember your password?{' '}
                  <Link
                    component="button"
                    variant="body2"
                    onClick={() => navigate('/login')}
                    sx={{ textDecoration: 'none', fontWeight: 'bold' }}
                  >
                    Login
                  </Link>
                </Typography>
              </Box>
            </>
          )}
        </Paper>
      </Container>
    </Box>
  );
};

export default ForgotPasswordPage;

