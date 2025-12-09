import React, { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { Box, Container, Paper, Typography, Button, Alert } from '@mui/material';
import { Email } from '@mui/icons-material';
import { toast } from 'react-toastify';
import * as authService from '../services/authService';

const VerifyEmailPendingPage = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const email = location.state?.email || localStorage.getItem('userEmail') || '';

  const handleResendVerification = async () => {
    if (!email) {
      toast.error('Email not found. Please sign up again.');
      navigate('/signup');
      return;
    }

    setLoading(true);
    try {
      await authService.resendVerification(email);
      toast.success('Verification email sent! Please check your inbox.');
    } catch (error) {
      const errorMessage = error.response?.data?.message || 'Failed to resend verification email';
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
            borderRadius: 2,
            textAlign: 'center'
          }}
        >
          <Email sx={{ fontSize: 64, color: 'primary.main', mb: 2 }} />
          <Typography variant="h5" gutterBottom>
            Check Your Email
          </Typography>
          <Typography variant="body1" sx={{ mt: 2, mb: 3, color: 'text.secondary' }}>
            We've sent a verification link to <strong>{email}</strong>
          </Typography>
          <Alert severity="info" sx={{ mb: 3 }}>
            Please click the link in the email to verify your account. The link will expire in 24 hours.
          </Alert>
          <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
            <Button
              variant="outlined"
              onClick={handleResendVerification}
              disabled={loading}
              fullWidth
            >
              {loading ? 'Sending...' : 'Resend Verification Email'}
            </Button>
            <Button
              variant="text"
              onClick={() => navigate('/login')}
              fullWidth
            >
              Back to Login
            </Button>
          </Box>
        </Paper>
      </Container>
    </Box>
  );
};

export default VerifyEmailPendingPage;

