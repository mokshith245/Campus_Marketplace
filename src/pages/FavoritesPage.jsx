import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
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
  TextField,
  InputAdornment,
  Button,
  CircularProgress
} from '@mui/material';
import { Search, Category as CategoryIcon, LocationOn, Star } from '@mui/icons-material';
import Navbar from '../components/common/Navbar';
import FavoriteIcon from '../components/common/FavoriteIcon';
import { fetchUserFavorites, selectFavoritesData, selectFavoritesLoading, selectFavoritesError } from '../store/slices/favoritesSlice';
import { getListingById } from '../services/listingService';

const FavoritesPage = () => {
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const favoritesData = useSelector(selectFavoritesData);
  const loading = useSelector(selectFavoritesLoading);
  const error = useSelector(selectFavoritesError);
  
  const [searchQuery, setSearchQuery] = useState('');
  const [listings, setListings] = useState([]);
  const [listingsLoading, setListingsLoading] = useState(false);

  // Fetch favorites on mount
  useEffect(() => {
    dispatch(fetchUserFavorites({ page: 0, size: 100 }));
  }, [dispatch]);

  // Fetch listing details for each favorite
  useEffect(() => {
    const fetchListingDetails = async () => {
      if (!favoritesData || favoritesData.length === 0) {
        setListings([]);
        return;
      }

      setListingsLoading(true);
      try {
        const listingPromises = favoritesData.map(fav => 
          getListingById(fav.listingId)
        );
        const listingResults = await Promise.allSettled(listingPromises);
        
        const successfulListings = listingResults
          .filter(result => result.status === 'fulfilled')
          .map(result => result.value);
        
        setListings(successfulListings);
      } catch (err) {
        console.error('Failed to fetch listing details:', err);
      } finally {
        setListingsLoading(false);
      }
    };

    fetchListingDetails();
  }, [favoritesData]);

  // Filter listings based on search query
  const filteredListings = listings.filter(listing => {
    if (!searchQuery.trim()) return true;
    const query = searchQuery.toLowerCase();
    return (
      listing.title?.toLowerCase().includes(query) ||
      listing.description?.toLowerCase().includes(query) ||
      listing.categoryName?.toLowerCase().includes(query)
    );
  });

  const handleListingClick = (listingId) => {
    navigate(`/listings/${listingId}`);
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
    const seconds = Math.floor((now - date) / 1000);
    
    if (seconds < 60) return 'Just now';
    if (seconds < 3600) return `${Math.floor(seconds / 60)}m ago`;
    if (seconds < 86400) return `${Math.floor(seconds / 3600)}h ago`;
    if (seconds < 604800) return `${Math.floor(seconds / 86400)}d ago`;
    return `${Math.floor(seconds / 604800)}w ago`;
  };

  const isLoadingData = loading || listingsLoading;

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: '#ffffff' }}>
      <Navbar />
      <Container maxWidth="lg" sx={{ py: 4 }}>
        {/* Header */}
        <Box sx={{ mb: 4, display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: 2 }}>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
            <Star sx={{ fontSize: 40, color: '#008080' }} />
            <Typography variant="h4" sx={{ color: '#008080', fontWeight: 'bold' }}>
              My Favorites
            </Typography>
          </Box>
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
        </Box>

        {/* Search Bar */}
        <Paper elevation={3} sx={{ p: 2, mb: 4, borderRadius: 2 }}>
          <TextField
            fullWidth
            placeholder="Search your favorites..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            InputProps={{
              startAdornment: (
                <InputAdornment position="start">
                  <Search />
                </InputAdornment>
              )
            }}
          />
        </Paper>

        {/* Error Alert */}
        {error && (
          <Alert severity="error" sx={{ mb: 3 }}>
            {error}
          </Alert>
        )}

        {/* Loading State */}
        {isLoadingData && (
          <Box sx={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: 200 }}>
            <CircularProgress sx={{ color: '#008080' }} />
          </Box>
        )}

        {/* Results Count */}
        {!isLoadingData && filteredListings.length > 0 && (
          <Typography variant="h6" gutterBottom sx={{ mb: 2, color: '#008080' }}>
            {filteredListings.length} {filteredListings.length === 1 ? 'item' : 'items'}
          </Typography>
        )}

        {/* Listings Grid */}
        {!isLoadingData && filteredListings.length > 0 && (
          <Grid container spacing={3}>
            {filteredListings.map((listing) => (
              <Grid item xs={12} sm={6} md={4} key={listing.id}>
                <Card
                  sx={{
                    height: '100%',
                    display: 'flex',
                    flexDirection: 'column',
                    cursor: 'pointer',
                    transition: 'transform 0.2s, box-shadow 0.2s',
                    position: 'relative',
                    '&:hover': {
                      transform: 'translateY(-4px)',
                      boxShadow: 6
                    }
                  }}
                  onClick={() => handleListingClick(listing.id)}
                >
                  {/* Favorite Star Icon */}
                  <Box sx={{ position: 'absolute', top: 8, right: 8, zIndex: 10 }}>
                    <FavoriteIcon listingId={listing.id} />
                  </Box>
                  
                  {listing.primaryImage ? (
                    <CardMedia
                      component="img"
                      image={listing.primaryImage}
                      sx={{
                        height: 200,
                        objectFit: 'cover'
                      }}
                    />
                  ) : (
                    <Box
                      sx={{
                        height: 200,
                        backgroundColor: '#e0e0e0',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center'
                      }}
                    >
                      <CategoryIcon sx={{ fontSize: 60, color: '#008080' }} />
                    </Box>
                  )}
                  <CardContent sx={{ flexGrow: 1 }}>
                    <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1, alignItems: 'flex-start' }}>
                      <Chip
                        label={listing.categoryName || listing.category || 'Uncategorized'}
                        size="small"
                        icon={<CategoryIcon />}
                        sx={{ mb: 1 }}
                      />
                      <Typography variant="h6" color="primary" sx={{ fontWeight: 'bold' }}>
                        {formatPrice(listing.price)}
                      </Typography>
                    </Box>
                    <Typography variant="h6" component="h3" gutterBottom noWrap>
                      {listing.title}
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
                      {listing.description}
                    </Typography>
                    <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', mt: 'auto' }}>
                      <Box sx={{ display: 'flex', alignItems: 'center' }}>
                        <LocationOn sx={{ fontSize: 16, mr: 0.5, color: 'text.secondary' }} />
                        <Typography variant="caption" color="text.secondary">
                          {listing.sellerName || 'Campus'}
                        </Typography>
                      </Box>
                      <Typography variant="caption" color="text.secondary">
                        {getTimeAgo(listing.createdAt)}
                      </Typography>
                    </Box>
                  </CardContent>
                </Card>
              </Grid>
            ))}
          </Grid>
        )}

        {/* Empty State */}
        {!isLoadingData && favoritesData.length === 0 && (
          <Paper sx={{ p: 4, textAlign: 'center' }}>
            <Star sx={{ fontSize: 60, color: '#ccc', mb: 2 }} />
            <Alert severity="info">
              You haven't favorited any items yet. Start browsing and click the star icon to save your favorite listings!
            </Alert>
          </Paper>
        )}

        {/* No Search Results */}
        {!isLoadingData && favoritesData.length > 0 && filteredListings.length === 0 && (
          <Paper sx={{ p: 4, textAlign: 'center' }}>
            <Alert severity="info">No favorites match your search. Try adjusting your search query.</Alert>
          </Paper>
        )}
      </Container>
    </Box>
  );
};

export default FavoritesPage;

