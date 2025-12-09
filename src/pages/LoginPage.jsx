import React from 'react';
import { Box, Container, Paper, Typography, Link, Button, Divider, Alert } from '@mui/material';
import { useNavigate } from 'react-router-dom';
import LoginForm from '../components/auth/LoginForm';
import { useAuth } from '../hooks/useAuth';

const LoginPage = () => {
  const navigate = useNavigate();
  const { mockLogin } = useAuth();

  const handleDevLogin = () => {
    mockLogin();
    navigate('/');
  };

  const handleAdminLogin = () => {
    navigate('/admin-login');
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
            Login
          </Typography>
          <LoginForm />
          <Box sx={{ textAlign: 'center', mt: 2 }}>
            <Typography variant="body2">
              Don't have an account?{' '}
              <Link
                component="button"
                variant="body2"
                onClick={() => navigate('/signup')}
                sx={{ textDecoration: 'none', fontWeight: 'bold' }}
              >
                Sign Up
              </Link>
            </Typography>
          </Box>
          <Box sx={{ textAlign: 'center', mt: 3 }}>
            <Button
              variant="contained"
              fullWidth
              onClick={() => navigate('/admin-login')}
              sx={{
                backgroundColor: '#008080',
                color: 'white',
                py: 1.2,
                '&:hover': {
                  backgroundColor: '#006666',
                }
              }}
            >
              Admin Login
            </Button>
          </Box>
          {/* Dev Login Button - Only in development */}
          {import.meta.env.DEV && (
            <>
              <Divider sx={{ my: 3 }}>
                <Typography variant="caption" color="text.secondary">
                  Development Mode
                </Typography>
              </Divider>
              <Alert severity="info" sx={{ mb: 2 }}>
                Backend not available?
              </Alert>
              <Button
                variant="contained"
                fullWidth
                onClick={handleDevLogin}
                sx={{
                  mb: 2,
                  backgroundColor: '#ff9800',
                  '&:hover': {
                    backgroundColor: '#f57c00',
                  }
                }}
              >
                🚀 Dev Login
              </Button>
              <Button
                variant="contained"
                fullWidth
                onClick={handleAdminLogin}
                sx={{
                  backgroundColor: '#008080',
                  '&:hover': {
                    backgroundColor: '#006666',
                  }
                }}
              >
                👨‍💼 Admin Login
              </Button>
            </>
          )}
        </Paper>
      </Container>
    </Box>
  );
};

export default LoginPage;
