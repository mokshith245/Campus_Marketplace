import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  Box,
  Container,
  Paper,
  Typography,
  Button,
  Grid,
  Chip,
  Divider,
  Avatar,
  Card,
  CardContent,
  CardMedia,
  Alert,
  CircularProgress,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogContentText,
  DialogActions
} from '@mui/material';
import {
  ArrowBack,
  Category as CategoryIcon,
  LocationOn,
  Message,
  Phone,
  Email,
  ShoppingCart,
  Report,
  Sell
} from '@mui/icons-material';
import Navbar from '../components/common/Navbar';
import FavoriteIcon from '../components/common/FavoriteIcon';
import CartIcon from '../components/common/CartIcon';
import ReportListingDialog from '../components/common/ReportListingDialog';
import { useAuth } from '../hooks/useAuth';
import { toast } from 'react-toastify';
import { useDispatch, useSelector } from 'react-redux';
import { addToCart, removeFromCart, selectIsInCart } from '../store/slices/cartSlice';
import * as listingService from '../services/listingService';
import { sendMessage } from '../services/messageService';
import api from '../services/api';

// Mock data for related listings fallback
const mockListings = [
  {
    id: 1,
    title: 'Calculus Textbook',
    description: 'Used calculus textbook in good condition. CMPE 202 edition. Perfect for students taking calculus this semester. Includes all chapters and practice problems. Some highlighting but overall in excellent shape. Bought new last semester, selling because I finished the course.',
    category: 'Textbooks',
    price: 45.99,
    image: null,
    sellerId: 1,
    sellerName: 'John Doe',
    sellerEmail: 'john.doe@university.edu',
    sellerPhone: '(555) 123-4567',
    createdAt: new Date(Date.now() - 2 * 60 * 60 * 1000),
    condition: 'Good',
    location: 'Engineering Building',
    distance: '0.5 mi',
    status: 'ACTIVE'
  },
  {
    id: 2,
    title: 'MacBook Pro 13"',
    description: '2020 MacBook Pro, 16GB RAM, 512GB SSD. Excellent condition. No scratches, battery health at 85%. Comes with original charger and box. Perfect for programming or design work.',
    category: 'Electronics',
    price: 899.99,
    image: null,
    sellerId: 2,
    sellerName: 'Jane Smith',
    sellerEmail: 'jane.smith@university.edu',
    sellerPhone: '(555) 234-5678',
    createdAt: new Date(Date.now() - 5 * 60 * 60 * 1000),
    condition: 'Excellent',
    location: 'Student Center',
    distance: '0.3 mi',
    status: 'SOLD'
  },
  {
    id: 3,
    title: 'Office Chair',
    description: 'Comfortable ergonomic office chair. Used for 1 year. Adjustable height and armrests. Great for long study sessions. Some wear on armrests but fully functional.',
    category: 'Furniture',
    price: 75.00,
    image: null,
    sellerId: 3,
    sellerName: 'Bob Johnson',
    sellerEmail: 'bob.johnson@university.edu',
    sellerPhone: '(555) 345-6789',
    createdAt: new Date(Date.now() - 24 * 60 * 60 * 1000),
    condition: 'Good',
    location: 'Residence Hall',
    distance: '0.8 mi',
    status: 'ACTIVE'
  },
  {
    id: 4,
    title: 'Data Structures Book',
    description: 'Introduction to Algorithms textbook. CMPE 130 required. Third edition, like new condition. No writing or highlighting.',
    category: 'Textbooks',
    price: 60.00,
    image: null,
    sellerId: 4,
    sellerName: 'Alice Williams',
    sellerEmail: 'alice.williams@university.edu',
    sellerPhone: '(555) 456-7890',
    createdAt: new Date(Date.now() - 3 * 24 * 60 * 60 * 1000),
    condition: 'Like New',
    location: 'Computer Science Building',
    distance: '0.2 mi',
    status: 'ACTIVE'
  },
  {
    id: 5,
    title: 'iPhone 12',
    description: 'iPhone 12, 128GB, unlocked. Comes with charger and case. Screen protector applied since day one. Battery health at 92%.',
    category: 'Electronics',
    price: 450.00,
    image: null,
    sellerId: 5,
    sellerName: 'Charlie Brown',
    sellerEmail: 'charlie.brown@university.edu',
    sellerPhone: '(555) 567-8901',
    createdAt: new Date(Date.now() - 6 * 60 * 60 * 1000),
    condition: 'Excellent',
    location: 'Library',
    distance: '0.4 mi',
    status: 'ACTIVE'
  }
];

const ListingDetailPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated, user } = useAuth();
  const dispatch = useDispatch();
  const cartItems = useSelector((state) => state.cart.items);
  const [listing, setListing] = useState(null);
  const [relatedListings, setRelatedListings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [reportDialogOpen, setReportDialogOpen] = useState(false);
  const [markSoldDialogOpen, setMarkSoldDialogOpen] = useState(false);

  useEffect(() => {
    const fetchListing = async () => {
      setLoading(true);
      try {
        // Fetch listing from backend API
        const data = await listingService.getListingById(parseInt(id));
        
        // Ensure createdAt is a Date object
        if (data && data.createdAt) {
          data.createdAt = data.createdAt instanceof Date 
            ? data.createdAt 
            : new Date(data.createdAt || Date.now());
        }
        
        setListing(data);

        // Get related listings (same category, excluding current listing)
        if (data) {
          try {
            const response = await api.get('/listings', {
              params: {
                categoryId: data.categoryId,
                page: 0,
                size: 4
              }
            });
            const allListings = response.data.content || response.data;
            const related = allListings
              .filter(l => l.id !== data.id && l.status === 'AVAILABLE')
              .slice(0, 3);
            setRelatedListings(related);
          } catch (error) {
            console.error('Error fetching related listings:', error);
            setRelatedListings([]);
          }
        } else {
          setRelatedListings([]);
        }
      } catch (error) {
        console.error('Error fetching listing:', error);
        toast.error('Failed to load listing details');
        setListing(null);
      } finally {
        setLoading(false);
      }
    };

    fetchListing();
  }, [id]);

  const formatPrice = (price) => {
    if (price === 0) return 'Free';
    return `$${price.toFixed(2)}`;
  };

  const formatDate = (date) => {
    if (!date) return 'N/A';
    const dateObj = date instanceof Date ? date : new Date(date);
    return dateObj.toLocaleDateString('en-US', { year: 'numeric', month: 'long', day: 'numeric' });
  };

  const isInCart = listing ? cartItems.some(item => item.id === listing.id) : false;

  // Helper function to check if current user is the seller
  const isSeller = () => {
    if (!user || !listing) return false;
    const currentUserId = user.userId || parseInt(localStorage.getItem('userId')) || 999;
    const listingSellerId = listing.sellerId;
    return currentUserId === listingSellerId || currentUserId === listingSellerId?.toString();
  };

  const handleAddToCart = () => {
    // Check if item is sold
    if (listing?.status === 'SOLD') {
      toast.error('This item has been sold and cannot be added to cart');
      return;
    }
    
    if (!isAuthenticated()) {
      toast.info('Please log in to add items to cart');
      navigate('/login', { state: { from: `/listings/${listing.id}` } });
      return;
    }
    
    if (isInCart) {
      dispatch(removeFromCart(listing.id));
      toast.success('Removed from cart');
    } else {
      dispatch(addToCart(listing));
      toast.success('Added to cart');
    }
  };

  if (loading) {
    return (
      <Box sx={{ minHeight: '100vh', backgroundColor: '#ffffff' }}>
        <Navbar />
        <Container maxWidth="lg" sx={{ py: 4, display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '60vh' }}>
          <CircularProgress sx={{ color: '#008080' }} />
        </Container>
      </Box>
    );
  }

  if (!listing) {
    return (
      <Box sx={{ minHeight: '100vh', backgroundColor: '#ffffff' }}>
        <Navbar />
        <Container maxWidth="lg" sx={{ py: 4 }}>
          <Button
            startIcon={<ArrowBack />}
            onClick={() => navigate('/')}
            sx={{ mb: 2 }}
          >
            Back to Listings
          </Button>
          <Paper elevation={3} sx={{ p: 4, borderRadius: 2, textAlign: 'center' }}>
            <Alert severity="error">Listing not found</Alert>
            <Button
              variant="contained"
              onClick={() => navigate('/')}
              sx={{ mt: 2, backgroundColor: '#008080' }}
            >
              Browse All Listings
            </Button>
          </Paper>
        </Container>
      </Box>
    );
  }

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: '#ffffff' }}>
      <Navbar />
      <Container maxWidth="lg" sx={{ py: 4 }}>
        {/* Back Button */}
        <Button
          startIcon={<ArrowBack />}
          onClick={() => navigate(-1)}
          sx={{ mb: 2, color: '#008080' }}
        >
          Back
        </Button>

        <Grid container spacing={4}>
          {/* Left Column - Product Images & Details */}
          <Grid item xs={12} md={8}>
            {/* Product Image */}
            <Paper
              elevation={3}
              sx={{
                mb: 3,
                borderRadius: 2,
                overflow: 'hidden',
                position: 'relative',
                backgroundColor: '#e0e0e0',
                width: '100%',
                aspectRatio: { xs: '1 / 1', md: '4 / 3' },
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                opacity: listing.status === 'SOLD' ? 0.7 : 1,
                transition: 'opacity 0.3s ease'
              }}
            >
              {(listing.primaryImage || (listing.images && listing.images.length > 0)) ? (
                <Box
                  component="img"
                  src={listing.primaryImage || listing.images[0]}
                  alt={listing.title}
                  sx={{
                    width: '100%',
                    height: '100%',
                    objectFit: 'contain',
                    backgroundColor: '#f5f5f5'
                  }}
                />
              ) : (
                <CategoryIcon sx={{ fontSize: 120, color: '#008080' }} />
              )}
              {listing.status !== 'SOLD' && (
                <>
                  <Box
                    sx={{
                      position: 'absolute',
                      top: 16,
                      right: 16,
                      zIndex: 10
                    }}
                  >
                    <FavoriteIcon listingId={listing.id} />
                  </Box>
                  <Box
                    sx={{
                      position: 'absolute',
                      top: 16,
                      left: 16,
                      zIndex: 10
                    }}
                  >
                    <CartIcon listing={listing} />
                  </Box>
                </>
              )}
              {listing.status === 'SOLD' && (
                <Chip
                  label="SOLD"
                  sx={{
                    position: 'absolute',
                    top: 16,
                    right: 16,
                    zIndex: 10,
                    backgroundColor: '#f44336',
                    color: 'white',
                    fontWeight: 'bold',
                    fontSize: '1rem',
                    py: 2.5,
                    px: 2
                  }}
                />
              )}
            </Paper>

            {/* Product Details */}
            <Paper elevation={3} sx={{ p: 4, borderRadius: 2, mb: 3 }}>
              <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 2 }}>
                <Box sx={{ flex: 1 }}>
                  <Typography variant="h4" gutterBottom sx={{ fontWeight: 'bold' }}>
                    {listing.title}
                  </Typography>
                  <Box sx={{ display: 'flex', gap: 1, alignItems: 'center', mb: 2, flexWrap: 'wrap' }}>
                    <Chip
                      label={listing.categoryName || listing.category}
                      icon={<CategoryIcon />}
                      size="small"
                      sx={{ backgroundColor: '#008080', color: 'white' }}
                    />
                    {listing.condition && (
                      <Chip
                        label={listing.condition}
                        size="small"
                        variant="outlined"
                      />
                    )}
                    {listing.status === 'SOLD' && (
                      <Chip
                        label="SOLD"
                        size="small"
                        sx={{ 
                          backgroundColor: '#f44336', 
                          color: 'white',
                          fontWeight: 'bold'
                        }}
                      />
                    )}
                  </Box>
                </Box>
                <Typography variant="h3" sx={{ fontWeight: 'bold', color: '#008080' }}>
                  {formatPrice(listing.price)}
                </Typography>
              </Box>

              <Divider sx={{ my: 3 }} />

              {/* Description */}
              <Typography variant="h6" gutterBottom sx={{ fontWeight: 'bold', mb: 2 }}>
                Description
              </Typography>
              <Typography variant="body1" paragraph sx={{ whiteSpace: 'pre-line', lineHeight: 1.8 }}>
                {listing.description}
              </Typography>

              <Divider sx={{ my: 3 }} />

              {/* Additional Info */}
              <Grid container spacing={2}>
                <Grid item xs={6} sm={3}>
                  <Typography variant="caption" color="text.secondary">
                    Listed On
                  </Typography>
                  <Typography variant="body2" sx={{ fontWeight: 'medium' }}>
                    {formatDate(listing.createdAt)}
                  </Typography>
                </Grid>
                <Grid item xs={6} sm={3}>
                  <Typography variant="caption" color="text.secondary">
                    Category
                  </Typography>
                  <Typography variant="body2" sx={{ fontWeight: 'medium' }}>
                    {listing.categoryName || listing.category}
                  </Typography>
                </Grid>
                {listing.condition && (
                  <Grid item xs={6} sm={3}>
                    <Typography variant="caption" color="text.secondary">
                      Condition
                    </Typography>
                    <Typography variant="body2" sx={{ fontWeight: 'medium' }}>
                      {listing.condition}
                    </Typography>
                  </Grid>
                )}
                {listing.location && (
                  <Grid item xs={6} sm={3}>
                    <Typography variant="caption" color="text.secondary">
                      Location
                    </Typography>
                    <Typography variant="body2" sx={{ fontWeight: 'medium' }}>
                      {listing.location}
                    </Typography>
                  </Grid>
                )}
              </Grid>
            </Paper>

            {/* Related Listings */}
            {relatedListings.length > 0 && (
              <Paper elevation={3} sx={{ p: 4, borderRadius: 2 }}>
                <Typography variant="h5" gutterBottom sx={{ fontWeight: 'bold', mb: 3 }}>
                  Similar Listings
                </Typography>
                <Grid container spacing={2}>
                  {relatedListings.map((related) => (
                    <Grid item xs={12} sm={6} md={4} key={related.id}>
                      <Card
                        sx={{
                          cursor: 'pointer',
                          transition: 'transform 0.2s, box-shadow 0.2s',
                          '&:hover': {
                            transform: 'translateY(-4px)',
                            boxShadow: 6
                          }
                        }}
                        onClick={() => navigate(`/listings/${related.id}`)}
                      >
                        <CardMedia
                          component="div"
                          sx={{
                            height: 150,
                            backgroundColor: '#e0e0e0',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center'
                          }}
                        >
                          <CategoryIcon sx={{ fontSize: 50, color: '#008080' }} />
                        </CardMedia>
                        <CardContent>
                          <Typography variant="subtitle1" noWrap sx={{ fontWeight: 'bold' }}>
                            {related.title}
                          </Typography>
                          <Typography variant="h6" sx={{ fontWeight: 'bold', mt: 1, color: '#008080' }}>
                            {formatPrice(related.price)}
                          </Typography>
                        </CardContent>
                      </Card>
                    </Grid>
                  ))}
                </Grid>
              </Paper>
            )}
          </Grid>

          {/* Right Column - Seller Info & Actions */}
          <Grid item xs={12} md={4}>
            <Paper elevation={3} sx={{ p: 3, borderRadius: 2, mb: 3, position: 'sticky', top: 100 }}>
              <Typography variant="h6" gutterBottom sx={{ fontWeight: 'bold', mb: 3 }}>
                Seller Information
              </Typography>

              <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
                <Avatar
                  sx={{
                    width: 60,
                    height: 60,
                    bgcolor: '#008080',
                    mr: 2,
                    fontSize: '1.5rem'
                  }}
                >
                  {listing.sellerName?.charAt(0).toUpperCase() || 'U'}
                </Avatar>
                <Box>
                  <Typography variant="h6" sx={{ fontWeight: 'bold' }}>
                    {listing.sellerName || 'Unknown Seller'}
                  </Typography>
                  <Box sx={{ display: 'flex', alignItems: 'center', mt: 0.5 }}>
                    <LocationOn sx={{ fontSize: 16, mr: 0.5, color: 'text.secondary' }} />
                    <Typography variant="caption" color="text.secondary">
                      {listing.location || 'Campus'}
                    </Typography>
                  </Box>
                </Box>
              </Box>

              <Divider sx={{ my: 3 }} />

              {/* Contact Info */}
              {listing.sellerEmail && (
                <Box sx={{ mb: 2 }}>
                  <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                    <Email sx={{ fontSize: 18, mr: 1, color: 'text.secondary' }} />
                    <Typography variant="body2">{listing.sellerEmail}</Typography>
                  </Box>
                </Box>
              )}

              <Divider sx={{ my: 3 }} />

              {/* Action Buttons */}
              {listing.status === 'SOLD' ? (
                <>
                  <Paper
                    elevation={0}
                    sx={{
                      p: 4,
                      mb: 3,
                      textAlign: 'center',
                      backgroundColor: '#fff3cd',
                      border: '2px solid #ffc107',
                      borderRadius: 2
                    }}
                  >
                    <Typography
                      variant="h4"
                      sx={{
                        fontWeight: 'bold',
                        color: '#856404',
                        mb: 1
                      }}
                    >
                      This item has been sold.
                    </Typography>
                    <Typography
                      variant="body1"
                      sx={{
                        color: '#856404',
                        opacity: 0.9
                      }}
                    >
                      This listing is no longer available for purchase.
                    </Typography>
                  </Paper>

                  <Button
                    variant="contained"
                    fullWidth
                    startIcon={<ShoppingCart />}
                    disabled
                    sx={{
                      mb: 2,
                      py: 1.5,
                      backgroundColor: '#ccc',
                      color: '#666'
                    }}
                  >
                    Add to Cart
                  </Button>
                </>
              ) : (
                <>
                  {/* Only show Add to Cart if user is NOT the seller */}
                  {!isSeller() && (
                    <Button
                      variant="contained"
                      fullWidth
                      startIcon={<ShoppingCart />}
                      onClick={handleAddToCart}
                      sx={{
                        mb: 2,
                        py: 1.5,
                        backgroundColor: isInCart ? '#ff9800' : '#008080',
                        '&:hover': {
                          backgroundColor: isInCart ? '#f57c00' : '#006666',
                        }
                      }}
                    >
                      {isInCart ? 'Remove from Cart' : 'Add to Cart'}
                    </Button>
                  )}
                  
                  {isAuthenticated() ? (
                    <>
                      {!isSeller() && (
                        <>
                          <Button
                            variant="contained"
                            fullWidth
                            startIcon={<Message />}
                            onClick={async () => {
                              try {
                                // Send initial message to create conversation
                                const response = await sendMessage(
                                  listing.id,
                                  "Hi, I'm interested in this item."
                                );
                                
                                // Navigate to the conversation
                                navigate(`/messages/${response.conversationId}`, {
                                  state: {
                                    conversationId: response.conversationId,
                                    otherUserId: listing.sellerId,
                                    otherUserName: listing.sellerName,
                                    listingId: listing.id,
                                    listingTitle: listing.title,
                                    listingImage: listing.primaryImage
                                  }
                                });
                              } catch (error) {
                                console.error('Error creating conversation:', error);
                                toast.error('Failed to start conversation. Please try again.');
                              }
                            }}
                            sx={{
                              mb: 2,
                              py: 1.5,
                              backgroundColor: '#008080',
                              '&:hover': {
                                backgroundColor: '#006666',
                              }
                            }}
                          >
                            Contact Seller
                          </Button>
                        </>
                      )}
                      
                      {/* Mark as Sold - Only for seller */}
                      {isAuthenticated() && user?.userId === listing.sellerId && listing.status !== 'SOLD' && (
                        <Button
                          variant="contained"
                          fullWidth
                          startIcon={<Sell />}
                          onClick={() => setMarkSoldDialogOpen(true)}
                          sx={{
                            mb: 2,
                            py: 1.5,
                            backgroundColor: '#4caf50',
                            '&:hover': {
                              backgroundColor: '#45a049',
                            }
                          }}
                        >
                          Mark as Sold
                        </Button>
                      )}
                    </>
                  ) : (
                    <Alert severity="info" sx={{ mb: 2 }}>
                      Please log in to contact the seller
                    </Alert>
                  )}
                  
                </>
              )}

              {/* Report Button - Only show if user is NOT the seller */}
              {!isSeller() && (
                <Button
                  variant="outlined"
                  fullWidth
                  startIcon={<Report />}
                  onClick={() => {
                    if (!isAuthenticated()) {
                      toast.info('Please log in to report listings');
                      navigate('/login', { state: { from: `/listings/${listing.id}` } });
                      return;
                    }
                    setReportDialogOpen(true);
                  }}
                  sx={{
                    mt: 2,
                    py: 1.5,
                    borderColor: '#ff9800',
                    color: '#ff9800',
                    '&:hover': {
                      borderColor: '#f57c00',
                      backgroundColor: 'rgba(255, 152, 0, 0.1)',
                    }
                  }}
                >
                  Report Listing
                </Button>
              )}
            </Paper>
          </Grid>
        </Grid>

        {/* Report Dialog */}
        <ReportListingDialog
          open={reportDialogOpen}
          onClose={() => setReportDialogOpen(false)}
          listingId={listing?.id}
          listingTitle={listing?.title}
        />

        {/* Mark as Sold Dialog */}
        <Dialog
          open={markSoldDialogOpen}
          onClose={() => setMarkSoldDialogOpen(false)}
        >
          <DialogTitle>Mark as Sold</DialogTitle>
          <DialogContent>
            <DialogContentText>
              Are you sure you want to mark "{listing?.title}" as sold? This action will remove the listing from the marketplace and it will no longer be visible to buyers.
            </DialogContentText>
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setMarkSoldDialogOpen(false)}>
              Cancel
            </Button>
            <Button
              variant="contained"
              onClick={async () => {
                try {
                  await api.post(`/listings/${listing.id}/sold`);
                  toast.success('Listing marked as sold successfully!');
                  setMarkSoldDialogOpen(false);
                  // Redirect to my listings page
                  navigate('/my-listings');
                } catch (error) {
                  console.error('Error marking as sold:', error);
                  toast.error('Failed to mark listing as sold');
                }
              }}
              sx={{
                backgroundColor: '#4caf50',
                '&:hover': {
                  backgroundColor: '#45a049'
                }
              }}
            >
              Mark as Sold
            </Button>
          </DialogActions>
        </Dialog>
      </Container>
    </Box>
  );
};

export default ListingDetailPage;

