import { useState, useEffect } from 'react';
import { Box, Container, Typography, Button, Paper, Grid, Card, CardContent, Chip, Divider, IconButton } from '@mui/material';
import { useAuth } from '../hooks/useAuth';
import { useNavigate } from 'react-router-dom';
import { useSelector } from 'react-redux';
import { 
  Logout, 
  Sell, 
  ShoppingCart, 
  Star, 
  TrendingUp,
  ArrowForward,
  Add
} from '@mui/icons-material';
import Navbar from '../components/common/Navbar';
import { selectCartItems, selectCartTotal } from '../store/slices/cartSlice';
import { selectFavorites } from '../store/slices/favoritesSlice';

const DashboardPage = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const cartItems = useSelector(selectCartItems);
  const cartTotal = useSelector(selectCartTotal);
  const favorites = useSelector(selectFavorites);
  const [userListings, setUserListings] = useState([]);
  const [purchaseHistory, setPurchaseHistory] = useState([]);

  useEffect(() => {
    // Load user's listings
    if (user) {
      // TODO: fetch from API
      // const response = await api.get('/listings/my-listings');
      // setUserListings(response.data);
      setUserListings([]);
      setPurchaseHistory([]);
    }
  }, [user]);

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  const formatPrice = (price) => {
    return `$${price.toFixed(2)}`;
  };

  const formatDate = (dateString) => {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' });
  };

  const activeListings = userListings.filter(l => l.status === 'ACTIVE');
  const soldListings = userListings.filter(l => l.status === 'SOLD');
  const totalEarnings = soldListings.reduce((sum, listing) => sum + (listing.price || 0), 0);

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: '#f7f9fa' }}>
      <Navbar />
      <Container maxWidth="lg" sx={{ py: 4 }}>
        {/* Header */}
        <Paper elevation={3} sx={{ p: 3, mb: 3, borderRadius: 2 }}>
          <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 2 }}>
            <Box>
              <Typography variant="h4" component="h1" sx={{ fontWeight: 'bold', color: '#008080', mb: 1 }}>
                Hello, {user?.firstName}!
              </Typography>
              <Typography variant="body1" color="text.secondary">
                {user?.email} • {user?.role}
              </Typography>
            </Box>
            <Box sx={{ display: 'flex', gap: 1 }}>
              <Button
                variant="outlined"
                onClick={() => navigate('/')}
                sx={{
                  borderColor: '#008080',
                  color: '#008080',
                  '&:hover': {
                    borderColor: '#006666',
                    backgroundColor: 'rgba(0, 128, 128, 0.1)',
                  }
                }}
              >
                Browse Listings
              </Button>
              <Button
                variant="outlined"
                startIcon={<Logout />}
                onClick={handleLogout}
              >
                Logout
              </Button>
            </Box>
          </Box>
        </Paper>

        {/* Stats Cards */}
        <Grid container spacing={3} sx={{ mb: 3 }}>
          <Grid item xs={12} sm={6} md={3}>
            <Card sx={{ backgroundColor: '#008080', color: 'white' }}>
              <CardContent>
                <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                  <Box>
                    <Typography variant="h4" sx={{ fontWeight: 'bold' }}>
                      {activeListings.length}
                    </Typography>
                    <Typography variant="body2">Active Listings</Typography>
                  </Box>
                  <Sell sx={{ fontSize: 40, opacity: 0.8 }} />
                </Box>
              </CardContent>
            </Card>
          </Grid>
          <Grid item xs={12} sm={6} md={3}>
            <Card sx={{ backgroundColor: '#4caf50', color: 'white' }}>
              <CardContent>
                <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                  <Box>
                    <Typography variant="h4" sx={{ fontWeight: 'bold' }}>
                      {soldListings.length}
                    </Typography>
                    <Typography variant="body2">Items Sold</Typography>
                  </Box>
                  <TrendingUp sx={{ fontSize: 40, opacity: 0.8 }} />
                </Box>
              </CardContent>
            </Card>
          </Grid>
          <Grid item xs={12} sm={6} md={3}>
            <Card sx={{ backgroundColor: '#ff9800', color: 'white' }}>
              <CardContent>
                <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                  <Box>
                    <Typography variant="h4" sx={{ fontWeight: 'bold' }}>
                      {formatPrice(totalEarnings)}
                    </Typography>
                    <Typography variant="body2">Total Earnings</Typography>
                  </Box>
                  <TrendingUp sx={{ fontSize: 40, opacity: 0.8 }} />
                </Box>
              </CardContent>
            </Card>
          </Grid>
          <Grid item xs={12} sm={6} md={3}>
            <Card sx={{ backgroundColor: '#2196f3', color: 'white' }}>
              <CardContent>
                <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                  <Box>
                    <Typography variant="h4" sx={{ fontWeight: 'bold' }}>
                      {favorites.length}
                    </Typography>
                    <Typography variant="body2">Favorites</Typography>
                  </Box>
                  <Star sx={{ fontSize: 40, opacity: 0.8 }} />
                </Box>
              </CardContent>
            </Card>
          </Grid>
        </Grid>

        <Grid container spacing={3}>
          {/* My Listings Section */}
          <Grid item xs={12} md={6}>
            <Paper elevation={3} sx={{ p: 3, borderRadius: 2, height: '100%' }}>
              <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
                <Typography variant="h5" sx={{ fontWeight: 'bold', color: '#008080' }}>
                  My Listings
                </Typography>
                <Button
                  size="small"
                  startIcon={<Add />}
                  onClick={() => navigate('/listings/create')}
                  sx={{ color: '#008080' }}
                >
                  Create New
                </Button>
              </Box>
              <Divider sx={{ mb: 2 }} />
              
              {userListings.length === 0 ? (
                <Box sx={{ textAlign: 'center', py: 4 }}>
                  <Sell sx={{ fontSize: 60, color: '#ccc', mb: 2 }} />
                  <Typography variant="body1" color="text.secondary" sx={{ mb: 2 }}>
                    You haven't created any listings yet
                  </Typography>
                  <Button
                    variant="contained"
                    startIcon={<Add />}
                    onClick={() => navigate('/listings/create')}
                    sx={{
                      backgroundColor: '#008080',
                      '&:hover': { backgroundColor: '#006666' }
                    }}
                  >
                    Create Your First Listing
                  </Button>
                </Box>
              ) : (
                <Box sx={{ maxHeight: 500, overflowY: 'auto' }}>
                  {userListings.map((listing, index) => (
                    <Box key={listing.id}>
                      <Card
                        sx={{
                          mb: 2,
                          cursor: 'pointer',
                          '&:hover': { boxShadow: 4 },
                          borderLeft: listing.status === 'SOLD' ? '4px solid #4caf50' : '4px solid #008080'
                        }}
                        onClick={() => navigate(`/listings/${listing.id}`)}
                      >
                        <CardContent>
                          <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                            <Box sx={{ flex: 1 }}>
                              <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 1 }}>
                                <Typography variant="h6" sx={{ fontWeight: 'bold' }}>
                                  {listing.title}
                                </Typography>
                                <Chip
                                  label={listing.status}
                                  size="small"
                                  color={listing.status === 'SOLD' ? 'success' : 'primary'}
                                />
                              </Box>
                              <Typography variant="body2" color="text.secondary" sx={{ mb: 1 }}>
                                {listing.category} • {formatDate(listing.createdAt)}
                              </Typography>
                              <Typography variant="h6" sx={{ color: '#008080', fontWeight: 'bold' }}>
                                {formatPrice(listing.price)}
                              </Typography>
                              {listing.viewCount > 0 && (
                                <Typography variant="caption" color="text.secondary">
                                  {listing.viewCount} views
                                </Typography>
                              )}
                            </Box>
                            <IconButton
                              onClick={(e) => {
                                e.stopPropagation();
                                navigate(`/listings/${listing.id}`);
                              }}
                            >
                              <ArrowForward />
                            </IconButton>
                          </Box>
                        </CardContent>
                      </Card>
                      {index < userListings.length - 1 && <Divider sx={{ my: 1 }} />}
                    </Box>
                  ))}
                </Box>
              )}
              
              {userListings.length > 0 && (
                <Button
                  fullWidth
                  variant="outlined"
                  onClick={() => navigate('/my-listings')}
                  sx={{ mt: 2, borderColor: '#008080', color: '#008080' }}
                >
                  View All Listings
                </Button>
              )}
            </Paper>
          </Grid>

          {/* Purchase History Section */}
          <Grid item xs={12} md={6}>
            <Paper elevation={3} sx={{ p: 3, borderRadius: 2, height: '100%' }}>
              <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
                <Typography variant="h5" sx={{ fontWeight: 'bold', color: '#008080' }}>
                  Purchase History
                </Typography>
                {cartItems.length > 0 && (
                  <Button
                    size="small"
                    startIcon={<ShoppingCart />}
                    onClick={() => navigate('/cart')}
                    sx={{ color: '#008080' }}
                  >
                    View Cart ({cartItems.length})
                  </Button>
                )}
              </Box>
              <Divider sx={{ mb: 2 }} />

              {/* Current Cart Items */}
              {cartItems.length > 0 && (
                <Box sx={{ mb: 3 }}>
                  <Typography variant="subtitle2" sx={{ fontWeight: 'bold', mb: 1, color: '#008080' }}>
                    Items in Cart ({cartItems.length})
                  </Typography>
                  {cartItems.slice(0, 2).map((item) => (
                    <Card key={item.id} sx={{ mb: 1, p: 1.5 }}>
                      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                        <Box sx={{ flex: 1 }}>
                          <Typography variant="body2" sx={{ fontWeight: 'medium' }}>
                            {item.title}
                          </Typography>
                          <Typography variant="caption" color="text.secondary">
                            {item.category}
                          </Typography>
                        </Box>
                        <Typography variant="body2" sx={{ fontWeight: 'bold', color: '#008080' }}>
                          {formatPrice(item.price)}
                        </Typography>
                      </Box>
                    </Card>
                  ))}
                  {cartItems.length > 2 && (
                    <Typography variant="caption" color="text.secondary" sx={{ ml: 1 }}>
                      +{cartItems.length - 2} more items
                    </Typography>
                  )}
                  <Typography variant="body2" sx={{ mt: 1, fontWeight: 'bold' }}>
                    Cart Total: {formatPrice(cartTotal)}
                  </Typography>
                </Box>
              )}

              {/* Purchase History */}
              {purchaseHistory.length === 0 && cartItems.length === 0 ? (
                <Box sx={{ textAlign: 'center', py: 4 }}>
                  <ShoppingCart sx={{ fontSize: 60, color: '#ccc', mb: 2 }} />
                  <Typography variant="body1" color="text.secondary" sx={{ mb: 2 }}>
                    No purchase history yet
                  </Typography>
                  <Button
                    variant="contained"
                    onClick={() => navigate('/')}
                    sx={{
                      backgroundColor: '#008080',
                      '&:hover': { backgroundColor: '#006666' }
                    }}
                  >
                    Browse Marketplace
                  </Button>
                </Box>
              ) : (
                <Box>
                  {purchaseHistory.length > 0 && (
                    <>
                      <Typography variant="subtitle2" sx={{ fontWeight: 'bold', mb: 1, color: '#008080' }}>
                        Recent Purchases
                      </Typography>
                      <Box sx={{ maxHeight: 300, overflowY: 'auto' }}>
                        {purchaseHistory.map((purchase, index) => (
                          <Box key={purchase.id}>
                            <Card
                              sx={{
                                mb: 2,
                                cursor: 'pointer',
                                '&:hover': { boxShadow: 4 },
                                borderLeft: '4px solid #4caf50'
                              }}
                              onClick={() => navigate(`/listings/${purchase.id}`)}
                            >
                              <CardContent>
                                <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                                  <Box sx={{ flex: 1 }}>
                                    <Typography variant="h6" sx={{ fontWeight: 'bold', mb: 0.5 }}>
                                      {purchase.title}
                                    </Typography>
                                    <Typography variant="body2" color="text.secondary" sx={{ mb: 1 }}>
                                      {purchase.category} • Purchased {formatDate(purchase.purchasedDate)}
                                    </Typography>
                                    <Typography variant="body2" color="text.secondary">
                                      Seller: {purchase.sellerName}
                                    </Typography>
                                    <Typography variant="h6" sx={{ color: '#4caf50', fontWeight: 'bold', mt: 1 }}>
                                      {formatPrice(purchase.price)}
                                    </Typography>
                                  </Box>
                                  <Chip
                                    label="Purchased"
                                    size="small"
                                    color="success"
                                    sx={{ ml: 1 }}
                                  />
                                </Box>
                              </CardContent>
                            </Card>
                            {index < purchaseHistory.length - 1 && <Divider sx={{ my: 1 }} />}
                          </Box>
                        ))}
                      </Box>
                    </>
                  )}
                </Box>
              )}
            </Paper>
          </Grid>
        </Grid>
      </Container>
    </Box>
  );
};

export default DashboardPage;

