import React, { useEffect, useState } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { Box, Container, Paper, Typography, Button, CircularProgress, Alert } from '@mui/material';
import { verifyEmail } from '../services/authService';
import { toast } from 'react-toastify';

const VerifyEmailPage = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [success, setSuccess] = useState(false);
  const [error, setError] = useState(null);

  const token = searchParams.get('token');

  useEffect(() => {
    const verify = async () => {
      if (!token) {
        setError('Verification token is missing');
        setLoading(false);
        return;
      }

      try {
        await verifyEmail(token);
        setSuccess(true);
        toast.success('Email verified successfully!');
      } catch (error) {
        const errorMessage = error.response?.data?.message || 'Invalid or expired verification token';
        setError(errorMessage);
        toast.error(errorMessage);
      } finally {
        setLoading(false);
      }
    };

    verify();
  }, [token]);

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
          {loading && (
            <>
              <CircularProgress sx={{ mb: 2 }} />
              <Typography variant="h6">Verifying your email...</Typography>
            </>
          )}

          {success && (
            <>
              <Typography variant="h5" gutterBottom color="success.main">
                Email Verified!
              </Typography>
              <Typography variant="body1" sx={{ mt: 2, mb: 3 }}>
                Your email has been successfully verified. You can now login to your account.
              </Typography>
              <Button
                variant="contained"
                onClick={() => navigate('/login')}
                fullWidth
                sx={{ backgroundColor: '#008080', '&:hover': { backgroundColor: '#006666' } }}
              >
                Go to Login
              </Button>
            </>
          )}

          {error && !loading && (
            <>
              <Alert severity="error" sx={{ mb: 2 }}>
                {error}
              </Alert>
              <Button
                variant="contained"
                onClick={() => navigate('/login')}
                fullWidth
                sx={{ backgroundColor: '#008080', '&:hover': { backgroundColor: '#006666' } }}
              >
                Go to Login
              </Button>
            </>
          )}
        </Paper>
      </Container>
    </Box>
  );
};

export default VerifyEmailPage;

