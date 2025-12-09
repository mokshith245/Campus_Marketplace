import { useSelector, useDispatch } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import {
  Box,
  Container,
  Paper,
  Typography,
  Grid,
  Card,
  CardContent,
  CardMedia,
  IconButton,
  Button,
  Chip,
  Divider,
  Alert
} from '@mui/material';
import {
  ShoppingCart as ShoppingCartIcon,
  Delete,
  Category as CategoryIcon,
  LocationOn,
  ArrowBack
} from '@mui/icons-material';
import Navbar from '../components/common/Navbar';
import { removeFromCart, clearCart, selectCartItems, selectCartTotal } from '../store/slices/cartSlice';

const CartPage = () => {
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const cartItems = useSelector(selectCartItems);
  const cartTotal = useSelector(selectCartTotal);

  const handleRemoveItem = (listingId) => {
    dispatch(removeFromCart(listingId));
  };

  const handleClearCart = () => {
    if (window.confirm('Are you sure you want to clear all items from your cart?')) {
      dispatch(clearCart());
    }
  };

  const formatPrice = (price) => {
    return `$${price.toFixed(2)}`;
  };

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: '#ffffff' }}>
      <Navbar />
      <Container maxWidth="lg" sx={{ py: 4 }}>
        {/* Header */}
        <Box sx={{ mb: 4, display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
            <ShoppingCartIcon sx={{ fontSize: 40, color: '#008080' }} />
            <Typography variant="h4" sx={{ color: '#008080', fontWeight: 'bold' }}>
              Shopping Cart
            </Typography>
          </Box>
          {cartItems.length > 0 && (
            <Button
              variant="outlined"
              color="error"
              onClick={handleClearCart}
            >
              Clear Cart
            </Button>
          )}
        </Box>

        <Grid container spacing={4}>
          {/* Cart Items */}
          <Grid item xs={12} md={8}>
            {cartItems.length === 0 ? (
              <Paper sx={{ p: 4, textAlign: 'center' }}>
                <ShoppingCartIcon sx={{ fontSize: 60, color: '#ccc', mb: 2 }} />
                <Alert severity="info" sx={{ mb: 2 }}>
                  Your cart is empty. Start adding items to your cart!
                </Alert>
                <Button
                  variant="contained"
                  startIcon={<ArrowBack />}
                  onClick={() => navigate('/')}
                  sx={{
                    backgroundColor: '#008080',
                    '&:hover': {
                      backgroundColor: '#006666',
                    }
                  }}
                >
                  Browse Listings
                </Button>
              </Paper>
            ) : (
              <>
                {cartItems.map((item) => (
                  <Card
                    key={item.id}
                    sx={{
                      mb: 2,
                      cursor: 'pointer',
                      transition: 'transform 0.2s, box-shadow 0.2s',
                      '&:hover': {
                        transform: 'translateY(-2px)',
                        boxShadow: 4
                      }
                    }}
                    onClick={() => navigate(`/listings/${item.id}`)}
                  >
                    <CardContent>
                      <Grid container spacing={2}>
                        {/* Image */}
                        <Grid item xs={12} sm={3}>
                          <CardMedia
                            component="div"
                            sx={{
                              height: 150,
                              backgroundColor: '#e0e0e0',
                              display: 'flex',
                              alignItems: 'center',
                              justifyContent: 'center',
                              borderRadius: 1
                            }}
                          >
                            {item.image ? (
                              <img
                                src={item.image}
                                alt={item.title}
                                style={{ width: '100%', height: '100%', objectFit: 'cover', borderRadius: '4px' }}
                              />
                            ) : (
                              <CategoryIcon sx={{ fontSize: 60, color: '#008080' }} />
                            )}
                          </CardMedia>
                        </Grid>

                        {/* Details */}
                        <Grid item xs={12} sm={7}>
                          <Box sx={{ display: 'flex', alignItems: 'flex-start', justifyContent: 'space-between' }}>
                            <Box sx={{ flex: 1 }}>
                              <Typography variant="h6" gutterBottom sx={{ fontWeight: 'bold' }}>
                                {item.title}
                              </Typography>
                              <Typography
                                variant="body2"
                                color="text.secondary"
                                sx={{
                                  mb: 2,
                                  overflow: 'hidden',
                                  textOverflow: 'ellipsis',
                                  display: '-webkit-box',
                                  WebkitLineClamp: 2,
                                  WebkitBoxOrient: 'vertical'
                                }}
                              >
                                {item.description}
                              </Typography>
                              <Box sx={{ display: 'flex', gap: 1, flexWrap: 'wrap', mb: 1 }}>
                                <Chip
                                  label={item.category}
                                  size="small"
                                  icon={<CategoryIcon />}
                                  sx={{ backgroundColor: '#008080', color: 'white' }}
                                />
                                {item.condition && (
                                  <Chip
                                    label={item.condition}
                                    size="small"
                                    variant="outlined"
                                  />
                                )}
                              </Box>
                              <Box sx={{ display: 'flex', alignItems: 'center', mt: 1 }}>
                                <LocationOn sx={{ fontSize: 16, mr: 0.5, color: 'text.secondary' }} />
                                <Typography variant="caption" color="text.secondary">
                                  {item.location || 'Campus'}
                                </Typography>
                              </Box>
                            </Box>
                          </Box>
                        </Grid>

                        {/* Price and Actions */}
                        <Grid item xs={12} sm={2}>
                          <Box sx={{ display: 'flex', flexDirection: 'column', alignItems: 'flex-end', height: '100%', justifyContent: 'space-between' }}>
                            <Typography variant="h5" sx={{ fontWeight: 'bold', color: '#008080', mb: 2 }}>
                              {formatPrice(item.price)}
                            </Typography>
                            <IconButton
                              color="error"
                              onClick={(e) => {
                                e.stopPropagation();
                                handleRemoveItem(item.id);
                              }}
                              aria-label="remove from cart"
                            >
                              <Delete />
                            </IconButton>
                          </Box>
                        </Grid>
                      </Grid>
                    </CardContent>
                  </Card>
                ))}
              </>
            )}
          </Grid>

          {/* Order Summary */}
          <Grid item xs={12} md={4}>
            <Paper
              elevation={3}
              sx={{
                p: 3,
                borderRadius: 2,
                position: 'sticky',
                top: 100
              }}
            >
              <Typography variant="h6" gutterBottom sx={{ fontWeight: 'bold', mb: 2 }}>
                Order Summary
              </Typography>
              
              <Box sx={{ mb: 2 }}>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                  <Typography variant="body2" color="text.secondary">
                    Items ({cartItems.length})
                  </Typography>
                  <Typography variant="body2">
                    {formatPrice(cartTotal)}
                  </Typography>
                </Box>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                  <Typography variant="body2" color="text.secondary">
                    Shipping
                  </Typography>
                  <Typography variant="body2">
                    Free
                  </Typography>
                </Box>
                <Divider sx={{ my: 2 }} />
                <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
                  <Typography variant="h6" sx={{ fontWeight: 'bold' }}>
                    Total
                  </Typography>
                  <Typography variant="h6" sx={{ fontWeight: 'bold', color: '#008080' }}>
                    {formatPrice(cartTotal)}
                  </Typography>
                </Box>
              </Box>

              <Button
                variant="outlined"
                fullWidth
                onClick={() => navigate('/')}
                sx={{
                  mt: 2,
                  py: 1.5,
                  borderColor: '#008080',
                  color: '#008080',
                  '&:hover': {
                    borderColor: '#006666',
                    backgroundColor: 'rgba(0, 128, 128, 0.1)',
                  }
                }}
              >
                Continue Shopping
              </Button>
            </Paper>
          </Grid>
        </Grid>
      </Container>
    </Box>
  );
};

export default CartPage;

