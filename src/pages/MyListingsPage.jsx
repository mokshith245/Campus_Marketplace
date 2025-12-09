import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import {
  Box,
  Container,
  Grid,
  Card,
  CardContent,
  CardMedia,
  Typography,
  Paper,
  Chip,
  Alert,
  Button,
  IconButton,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogContentText,
  DialogActions
} from '@mui/material';
import { 
  Category as CategoryIcon, 
  LocationOn, 
  Edit, 
  Delete,
  Add,
  Sell,
  AccessTime
} from '@mui/icons-material';
import Navbar from '../components/common/Navbar';
import { toast } from 'react-toastify';
import * as listingService from '../services/listingService';
import styles from './HomePage.module.css';

const MyListingsPage = () => {
  const navigate = useNavigate();
  const { user } = useAuth();
  const [listings, setListings] = useState([]);
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false);
  const [listingToDelete, setListingToDelete] = useState(null);
  const [markSoldDialogOpen, setMarkSoldDialogOpen] = useState(false);
  const [listingToMarkSold, setListingToMarkSold] = useState(null);

  useEffect(() => {
    const fetchMyListings = async () => {
      if (!user) {
        console.warn('No user found - cannot load listings');
        return;
      }
      
      try {
        const userId = user.userId || parseInt(localStorage.getItem('userId')) || 999;
        const data = await listingService.getMyListings(userId);
        
        if (!Array.isArray(data)) {
          console.error('Expected array of listings but got:', data);
          setListings([]);
          return;
        }
        
        // Filter listings where user is the seller
        const userIdNum = parseInt(userId);
        const userListings = data.filter(listing => {
          const listingSellerId = parseInt(listing.sellerId);
          return listingSellerId === userIdNum;
        });
        
        setListings(userListings);
      } catch (error) {
        console.error('Error loading listings:', error);
        toast.error('Failed to load your listings');
        setListings([]);
      }
    };
    
    fetchMyListings();
  }, [user]);

  const handleListingClick = (listingId) => {
    navigate(`/listings/${listingId}`);
  };

  const handleEdit = (e, listingId) => {
    e.stopPropagation();
    navigate(`/listings/${listingId}/edit`);
  };

  const handleDelete = (e, listingId) => {
    e.stopPropagation();
    setListingToDelete(listingId);
    setDeleteDialogOpen(true);
  };

  const confirmDelete = async () => {
    if (listingToDelete) {
      try {
        // Call backend API to delete listing
        await listingService.deleteListing(listingToDelete);
        
        const listing = listings.find(l => l.id === listingToDelete);
        setListings(listings.filter(l => l.id !== listingToDelete));
        
        toast.success(`${listing?.title || 'Listing'} deleted successfully`);
        setDeleteDialogOpen(false);
        setListingToDelete(null);
      } catch (error) {
        console.error('Error deleting listing:', error);
        toast.error('Failed to delete listing');
      }
    }
  };

  const handleMarkSoldClick = (e, listingId) => {
    e.stopPropagation();
    
    // Security check: Verify user is logged in and is the seller
    if (!user) {
      toast.info('Please log in to mark items as sold');
      navigate('/login');
      return;
    }
    
    const listing = listings.find(l => l.id === listingId);
    if (!isSeller(listing)) {
      toast.error('You can only mark your own listings as sold');
      return;
    }
    
    setListingToMarkSold(listingId);
    setMarkSoldDialogOpen(true);
  };

  const confirmMarkSold = async () => {
    if (!listingToMarkSold) return;

    // Final security check before marking as sold
    const listing = listings.find(l => l.id === listingToMarkSold);
    if (!user) {
      toast.error('Please log in to mark items as sold');
      setMarkSoldDialogOpen(false);
      return;
    }
    
    if (!isSeller(listing)) {
      toast.error('You can only mark your own listings as sold');
      setMarkSoldDialogOpen(false);
      return;
    }

    try {
      await listingService.markListingAsSold(listingToMarkSold, user.userId);
      
      // Update local state
      setListings(listings.map(l => 
        l.id === listingToMarkSold ? { ...l, status: 'SOLD' } : l
      ));
      
      toast.success(`${listing?.title || 'Listing'} marked as sold`);
      setMarkSoldDialogOpen(false);
      setListingToMarkSold(null);
    } catch (error) {
      console.error('Error marking listing as sold:', error);
      toast.error('Failed to mark listing as sold');
    }
  };

  // Helper function to check if current user is the seller
  const isSeller = (listing) => {
    if (!user || !listing) return false;
    const currentUserId = user.userId || parseInt(localStorage.getItem('userId'));
    const listingSellerId = listing.sellerId;
    return currentUserId === listingSellerId || currentUserId === listingSellerId?.toString();
  };

  const formatPrice = (price) => {
    if (price === 0) return 'Free';
    return `$${price.toFixed(2)}`;
  };

  const getTimeAgo = (dateString) => {
    if (!dateString) return 'Unknown';
    
    const date = new Date(dateString);
    if (isNaN(date.getTime())) return 'Unknown';
    
    const now = new Date();
    const diffMs = now - date;
    const diffMins = Math.floor(diffMs / 60000);
    const diffHours = Math.floor(diffMs / 3600000);
    const diffDays = Math.floor(diffMs / 86400000);

    if (diffMins < 60) return `${diffMins}m ago`;
    if (diffHours < 24) return `${diffHours}h ago`;
    if (diffDays < 7) return `${diffDays}d ago`;
    return date.toLocaleDateString();
  };

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: '#f7f9fa' }}>
      <Navbar />
      <Container maxWidth="lg" sx={{ py: 4 }}>
        <Box sx={{ mb: 4, display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: 2 }}>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
            <Sell sx={{ fontSize: 40, color: '#008080' }} />
            <Typography variant="h4" sx={{ color: '#008080', fontWeight: 'bold' }}>
              My Listings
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
              variant="contained"
              startIcon={<Add />}
              onClick={() => navigate('/listings/create')}
              sx={{
                backgroundColor: '#008080',
                '&:hover': {
                  backgroundColor: '#006666',
                }
              }}
            >
              Create Listing
            </Button>
          </Box>
        </Box>

        {/* User Status Check */}
        {!user && (
          <Alert severity="warning" sx={{ mb: 2 }}>
            Please log in to view your listings. The page will automatically load listings once you're logged in.
          </Alert>
        )}

        {/* Results Count */}
        <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
          {listings.length} {listings.length === 1 ? 'listing' : 'listings'}
          {listings.length > 0 && listings.filter(l => l.status === 'SOLD').length > 0 && (
            <span style={{ marginLeft: '10px' }}>
              ({listings.filter(l => l.status === 'SOLD').length} sold)
            </span>
          )}
        </Typography>

        {listings.length > 0 ? (
          <div className={styles.listingGrid}>
            {listings.map((listing) => {
              const isSold = listing.status === 'SOLD';
              const isPending = listing.status === 'PENDING_APPROVAL';
              return (
                <Paper
                  key={listing.id}
                  className={styles.listingCard}
                  onClick={() => handleListingClick(listing.id)}
                  elevation={2}
                  sx={{
                    cursor: 'pointer',
                    transition: 'all 0.2s',
                    position: 'relative',
                    opacity: isSold ? 0.7 : 1,
                    '&:hover': {
                      elevation: 4,
                      transform: isSold ? 'translateY(0)' : 'translateY(-2px)'
                    }
                  }}
                >
                  <Box sx={{ position: 'relative' }}>
                    {!isSold && (
                      <Box sx={{ position: 'absolute', top: 8, right: 8, zIndex: 10, display: 'flex', gap: 0.5, backgroundColor: 'rgba(255, 255, 255, 0.9)', borderRadius: 1 }}>
                        <IconButton
                          size="small"
                          onClick={(e) => handleEdit(e, listing.id)}
                          sx={{
                            '&:hover': {
                              backgroundColor: 'rgba(0, 128, 128, 0.1)',
                            }
                          }}
                        >
                          <Edit fontSize="small" sx={{ color: '#008080' }} />
                        </IconButton>
                        <IconButton
                          size="small"
                          onClick={(e) => handleDelete(e, listing.id)}
                          sx={{
                            '&:hover': {
                              backgroundColor: 'rgba(211, 47, 47, 0.1)',
                            }
                          }}
                        >
                          <Delete fontSize="small" color="error" />
                        </IconButton>
                      </Box>
                    )}
                    
                    {isSold && (
                      <Chip
                        label="SOLD"
                        size="small"
                        sx={{
                          position: 'absolute',
                          top: 8,
                          left: 8,
                          zIndex: 15,
                          backgroundColor: '#d32f2f',
                          color: 'white',
                          fontWeight: 'bold',
                        }}
                      />
                    )}
                    {isPending && (
                      <Chip
                        label="PENDING"
                        size="small"
                        sx={{
                          position: 'absolute',
                          top: 8,
                          left: 8,
                          zIndex: 15,
                          backgroundColor: '#ed6c02',
                          color: 'white',
                          fontWeight: 'bold',
                        }}
                      />
                    )}
                    
                    <div className={styles.cardMedia}>
                      {(listing.primaryImage || (listing.images && listing.images.length > 0)) ? (
                        <img 
                          src={listing.primaryImage || listing.images[0]} 
                          alt={listing.title} 
                          style={{ 
                            width: '100%', 
                            height: '100%', 
                            objectFit: 'cover',
                            filter: isSold ? 'grayscale(50%)' : 'none'
                          }} 
                        />
                      ) : (
                        <CategoryIcon sx={{ fontSize: 60, color: isSold ? '#999' : '#008080' }} />
                      )}
                    </div>
                  </Box>
                  <div className={styles.cardContent}>
                    <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 1 }}>
                      <Typography variant="h6" sx={{ fontWeight: 'bold', color: isSold ? '#999' : '#008080', flex: 1 }}>
                        {formatPrice(listing.price)}
                      </Typography>
                    </Box>
                    <Typography variant="subtitle1" sx={{ fontWeight: 600, mb: 0.5, color: isSold ? '#999' : 'inherit' }}>
                      {listing.title}
                    </Typography>
                    <Typography 
                      variant="body2" 
                      color={isSold ? 'text.disabled' : 'text.secondary'}
                      sx={{ 
                        mb: 1, 
                        display: '-webkit-box', 
                        WebkitLineClamp: 2, 
                        WebkitBoxOrient: 'vertical', 
                        overflow: 'hidden' 
                      }}
                    >
                      {listing.description}
                    </Typography>
                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, flexWrap: 'wrap', mt: 'auto' }}>
                      <Chip
                        label={listing.category || listing.categoryName || 'Uncategorized'}
                        size="small"
                        sx={{ backgroundColor: '#e3f2fd', color: '#008080', fontSize: '0.7rem' }}
                      />
                      <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
                        <LocationOn sx={{ fontSize: 14, color: isSold ? '#999' : 'text.secondary' }} />
                        <Typography variant="caption" color={isSold ? 'text.disabled' : 'text.secondary'}>
                          {listing.location || 'Campus'}
                        </Typography>
                      </Box>
                      <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5, ml: 'auto' }}>
                        <AccessTime sx={{ fontSize: 14, color: isSold ? '#999' : 'text.secondary' }} />
                        <Typography variant="caption" color={isSold ? 'text.disabled' : 'text.secondary'}>
                          {getTimeAgo(listing.createdAt)}
                        </Typography>
                      </Box>
                    </Box>
                    {!isSold && listing.status === 'ACTIVE' && isSeller(listing) && (
                      <Button
                        fullWidth
                        size="small"
                        variant="outlined"
                        onClick={(e) => handleMarkSoldClick(e, listing.id)}
                        sx={{ 
                          mt: 1.5,
                          borderColor: '#008080',
                          color: '#008080',
                          '&:hover': {
                            borderColor: '#006666',
                            backgroundColor: 'rgba(0, 128, 128, 0.1)',
                          }
                        }}
                      >
                        Mark as Sold
                      </Button>
                    )}
                  </div>
                </Paper>
              );
            })}
          </div>
        ) : (
          <Paper sx={{ p: 4, textAlign: 'center' }}>
            <Sell sx={{ fontSize: 60, color: '#ccc', mb: 2 }} />
            <Alert severity="info" sx={{ mb: 2 }}>
              You haven't created any listings yet. Click "Create Listing" to start selling!
            </Alert>
            <Button
              variant="contained"
              startIcon={<Add />}
              onClick={() => navigate('/listings/create')}
              sx={{
                backgroundColor: '#008080',
                '&:hover': {
                  backgroundColor: '#006666',
                }
              }}
            >
              Create Your First Listing
            </Button>
          </Paper>
        )}

        <Dialog
          open={deleteDialogOpen}
          onClose={() => setDeleteDialogOpen(false)}
        >
          <DialogTitle>Delete Listing?</DialogTitle>
          <DialogContent>
            <DialogContentText>
              Are you sure you want to delete this listing? This action cannot be undone.
            </DialogContentText>
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setDeleteDialogOpen(false)}>Cancel</Button>
            <Button onClick={confirmDelete} color="error" variant="contained">
              Delete
            </Button>
          </DialogActions>
        </Dialog>

        <Dialog
          open={markSoldDialogOpen}
          onClose={() => {
            setMarkSoldDialogOpen(false);
            setListingToMarkSold(null);
          }}
        >
          <DialogTitle>Mark as Sold?</DialogTitle>
          <DialogContent>
            <DialogContentText>
              Are you sure? This item will no longer appear in search. The listing will be marked as sold and removed from active listings. You can still view it in your listings history.
            </DialogContentText>
          </DialogContent>
          <DialogActions>
            <Button onClick={() => {
              setMarkSoldDialogOpen(false);
              setListingToMarkSold(null);
            }}>
              Cancel
            </Button>
            <Button 
              onClick={confirmMarkSold} 
              variant="contained"
              sx={{
                backgroundColor: '#008080',
                '&:hover': {
                  backgroundColor: '#006666'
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

export default MyListingsPage;

