import React from 'react';
import { Box, Container, Paper, Typography, Link } from '@mui/material';
import { useNavigate } from 'react-router-dom';
import SignUpForm from '../components/auth/SignUpForm';

const SignUpPage = () => {
  const navigate = useNavigate();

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
            Create Account
          </Typography>
          <SignUpForm />
          <Box sx={{ textAlign: 'center', mt: 2 }}>
            <Typography variant="body2">
              Already have an account?{' '}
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
          <Box sx={{ textAlign: 'center', mt: 2 }}>
            <Link
              component="button"
              variant="body2"
              onClick={() => navigate('/')}
              sx={{ textDecoration: 'none', color: '#008080', fontWeight: 'bold' }}
            >
              Browse Items
            </Link>
          </Box>
        </Paper>
      </Container>
    </Box>
  );
};

export default SignUpPage;
