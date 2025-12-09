import { useState, useEffect, useCallback, useMemo } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { useDebounce } from 'use-debounce';
import { toast } from 'react-toastify';
import api from '../services/api';
import * as categoryService from '../services/categoryService';
import {
  Box,
  Container,
  Typography,
  Paper,
  Chip,
  Alert,
  ToggleButton,
  ToggleButtonGroup,
  IconButton,
  Skeleton,
  CircularProgress,
  TextField,
  InputAdornment,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Slider,
  Button,
  Collapse,
  Divider
} from '@mui/material';
import { 
  Category as CategoryIcon, 
  LocationOn, 
  ViewModule, 
  ViewList,
  AccessTime,
  Refresh,
  Search,
  Clear,
  FilterList,
  ExpandMore,
  ExpandLess
} from '@mui/icons-material';
import styles from './HomePage.module.css';
import Navbar from '../components/common/Navbar';
import CartIcon from '../components/common/CartIcon';
import FavoriteIcon from '../components/common/FavoriteIcon';
import AIChatBot from '../components/chat/AIChatBot';
import { useAuth } from '../hooks/useAuth';

// Mock data for listings
const sortOptions = [
  { value: "recent", label: "Most Recent" },
  { value: "priceLow", label: "Price: Low to High" },
  { value: "priceHigh", label: "Price: High to Low" },
  { value: "distance", label: "Distance: Nearest First" },
];

const conditionOptions = ['All', 'Like New', 'Excellent', 'Good', 'Used'];
const datePostedOptions = [
  { value: 'all', label: 'All Time' },
  { value: 'today', label: 'Today' },
  { value: 'week', label: 'This Week' },
  { value: 'month', label: 'This Month' },
];

const ListingSkeleton = ({ viewMode }) => (
  <Paper
    elevation={2}
    sx={{
      borderRadius: 2,
      overflow: 'hidden',
      border: '1px solid #e0e0e0'
    }}
  >
    <Skeleton variant="rectangular" width="100%" height={viewMode === 'grid' ? 240 : 200} />
    <Box sx={{ p: 2 }}>
      <Skeleton variant="text" width="40%" height={32} sx={{ mb: 1 }} />
      <Skeleton variant="text" width="100%" height={24} sx={{ mb: 0.5 }} />
      <Skeleton variant="text" width="80%" height={24} sx={{ mb: 1 }} />
      <Box sx={{ display: 'flex', gap: 1, mt: 2 }}>
        <Skeleton variant="rounded" width={80} height={24} />
        <Skeleton variant="text" width="60%" height={20} />
      </Box>
    </Box>
  </Paper>
);

function HomePage() {
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const [searchParams, setSearchParams] = useSearchParams();
  
  // State from URL params or defaults
  const [viewMode, setViewMode] = useState(searchParams.get('view') || 'grid');
  const [listings, setListings] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [refreshing, setRefreshing] = useState(false);
  const [searchQuery, setSearchQuery] = useState(searchParams.get('q') || '');
  const [category, setCategory] = useState(searchParams.get('category') || '');
  const [priceRange, setPriceRange] = useState([
    parseInt(searchParams.get('minPrice')) || 0,
    parseInt(searchParams.get('maxPrice')) || 1500
  ]);
  const [sortBy, setSortBy] = useState(searchParams.get('sort') || "recent");
  const [condition, setCondition] = useState(searchParams.get('condition') || 'All');
  const [datePosted, setDatePosted] = useState(searchParams.get('datePosted') || 'all');
  const [showAdvancedFilters, setShowAdvancedFilters] = useState(false);
  const [quickFilter, setQuickFilter] = useState(searchParams.get('quickFilter') || null);

  // Debounce search query
  const [debouncedSearch] = useDebounce(searchQuery, 300);

  // Update URL params when filters change
  useEffect(() => {
    const params = new URLSearchParams();
    if (debouncedSearch) params.set('q', debouncedSearch);
    if (category) params.set('category', category);
    if (priceRange[0] > 0) params.set('minPrice', priceRange[0].toString());
    if (priceRange[1] < 1500) params.set('maxPrice', priceRange[1].toString());
    if (sortBy !== 'recent') params.set('sort', sortBy);
    if (viewMode !== 'grid') params.set('view', viewMode);
    if (condition !== 'All') params.set('condition', condition);
    if (datePosted !== 'all') params.set('datePosted', datePosted);
    if (quickFilter) params.set('quickFilter', quickFilter);
    
    setSearchParams(params, { replace: true });
  }, [debouncedSearch, category, priceRange, sortBy, viewMode, condition, datePosted, quickFilter, setSearchParams]);

  // Fetch categories on mount
  useEffect(() => {
    const fetchCategories = async () => {
      try {
        const data = await categoryService.getAllCategories();
        // Only get top-level categories (those without parentId)
        const topLevelCategories = data.filter(cat => !cat.parentId);
        setCategories(topLevelCategories);
      } catch (err) {
        console.error('Error fetching categories:', err);
      }
    };
    fetchCategories();
  }, []);

  useEffect(() => {
    const fetchListings = async () => {
      // Only fetch if user is authenticated
      if (!isAuthenticated()) {
        setLoading(false);
        setListings([]);
        return;
      }

      try {
        setLoading(true);
        setError(null);
        
        // Call real API to get listings
        const response = await api.get('/listings');
        const data = response.data;
        
        // Handle paginated response
        const listingsData = data.content || data;
        
        // Filter out SOLD and PENDING_APPROVAL listings - show AVAILABLE and ACTIVE
        const activeListings = listingsData.filter(listing => 
          listing.status === 'AVAILABLE' || listing.status === 'ACTIVE'
        );
        
        setListings(activeListings);
      } catch (err) {
        console.error('Error fetching listings:', err);
        // Don't show error messages for auth issues or when user is not logged in
        if (err.response?.status === 401 || !isAuthenticated()) {
          setError(null);
          setListings([]);
        } else {
          // Only show error for actual server errors when user is authenticated
          setError('Failed to load listings. Please try again.');
          setListings([]);
        }
      } finally {
        setLoading(false);
        setRefreshing(false);
      }
    };

    fetchListings();
  }, [isAuthenticated]);

  // Refetch listings when page becomes visible (e.g., returning from another tab/page)
  useEffect(() => {
    const handleVisibilityChange = () => {
      if (document.visibilityState === 'visible' && isAuthenticated()) {
        const fetchListings = async () => {
          try {
            const response = await api.get('/listings');
            const data = response.data;
            const listingsData = data.content || data;
            const activeListings = listingsData.filter(listing => 
              listing.status === 'AVAILABLE' || listing.status === 'ACTIVE'
            );
            setListings(activeListings);
          } catch (err) {
            console.error('Error refreshing listings:', err);
          }
        };
        fetchListings();
      }
    };

    document.addEventListener('visibilitychange', handleVisibilityChange);
    return () => document.removeEventListener('visibilitychange', handleVisibilityChange);
  }, [isAuthenticated]);

  // Memoized filter function
  const filteredListings = useMemo(() => {
    return listings.filter(listing => {
      // Hide sold listings from search results
      if (listing.status === 'SOLD') return false;
      
      // Hide pending approval listings - only show ACTIVE listings on homepage
      if (listing.status === 'PENDING_APPROVAL') return false;
      
      const matchesSearch =
        listing.title?.toLowerCase().includes(debouncedSearch?.toLowerCase() || '') ||
        listing.description?.toLowerCase().includes(debouncedSearch?.toLowerCase() || '');
      const matchesCategory = !category || listing.categoryName === category || listing.categoryId === parseInt(category);
      const matchesPrice = listing.price >= priceRange[0] && listing.price <= priceRange[1];
      const matchesCondition = condition === 'All' || listing.condition === condition;
      
      // Date posted filter
      const now = new Date();
      const listingDate = new Date(listing.createdAt);
      let matchesDate = true;
      if (datePosted === 'today') {
        matchesDate = listingDate.toDateString() === now.toDateString();
      } else if (datePosted === 'week') {
        const weekAgo = new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000);
        matchesDate = listingDate >= weekAgo;
      } else if (datePosted === 'month') {
        const monthAgo = new Date(now.getTime() - 30 * 24 * 60 * 60 * 1000);
        matchesDate = listingDate >= monthAgo;
      }

      // Quick filters
      if (quickFilter === 'free') {
        return matchesSearch && matchesCategory && listing.price === 0 && matchesCondition && matchesDate;
      } else if (quickFilter === 'under50') {
        return matchesSearch && matchesCategory && listing.price > 0 && listing.price < 50 && matchesCondition && matchesDate;
      } else if (quickFilter === 'today') {
        return matchesSearch && matchesCategory && matchesPrice && matchesCondition && listingDate.toDateString() === now.toDateString();
      }

      return matchesSearch && matchesCategory && matchesPrice && matchesCondition && matchesDate;
    });
  }, [listings, debouncedSearch, category, priceRange, condition, datePosted, quickFilter]);

  // Memoized sort function
  const sortedListings = useMemo(() => {
    return [...filteredListings].sort((a, b) => {
      if (sortBy === "priceLow") return a.price - b.price;
      if (sortBy === "priceHigh") return b.price - a.price;
      if (sortBy === "distance") {
        const distA = parseFloat(a.distance) || 0;
        const distB = parseFloat(b.distance) || 0;
        return distA - distB;
      }
      return new Date(b.createdAt) - new Date(a.createdAt); // Most recent
    });
  }, [filteredListings, sortBy]);

  const getTimeAgo = useCallback((dateString) => {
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
  }, []);

  const handleListingClick = useCallback((id) => {
    navigate(`/listings/${id}`);
  }, [navigate]);

  const handleRefresh = useCallback(async () => {
    setRefreshing(true);
    try {
      const response = await api.get('/listings');
      const data = response.data;
      const listingsData = data.content || data;
      const activeListings = listingsData.filter(listing => 
        listing.status === 'AVAILABLE' || listing.status === 'ACTIVE'
      );
      setListings(activeListings);
    } catch (err) {
      console.error('Failed to refresh listings:', err);
    } finally {
      setRefreshing(false);
    }
  }, []);

  const formatPrice = useCallback((price) => {
    if (price === 0) return 'Free';
    return `$${price.toFixed(2)}`;
  }, []);

  const handleClearFilters = useCallback(() => {
    setSearchQuery('');
    setCategory('');
    setPriceRange([0, 1500]);
    setCondition('All');
    setDatePosted('all');
    setQuickFilter(null);
  }, []);

  const handleQuickFilter = useCallback((filter) => {
    if (quickFilter === filter) {
      setQuickFilter(null);
    } else {
      setQuickFilter(filter);
      if (filter === 'free') {
        setPriceRange([0, 0]);
      } else if (filter === 'under50') {
        setPriceRange([0, 50]);
      } else if (filter === 'today') {
        setDatePosted('today');
      }
    }
  }, [quickFilter]);

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: '#f7f9fa' }}>
      <Navbar />
      
      {/* Hero/Landing Section */}
      {!isAuthenticated() && (
        <Box
          sx={{
            backgroundColor: '#008080',
            color: 'white',
            py: { xs: 6, md: 8 },
            mb: 4
          }}
        >
          <Container maxWidth="lg">
            <Box sx={{ textAlign: 'center', maxWidth: 800, mx: 'auto' }}>
              <Typography
                variant="h2"
                component="h1"
                sx={{
                  fontWeight: 'bold',
                  mb: 2,
                  fontSize: { xs: '2rem', md: '3rem' }
                }}
              >
                Welcome to Campus Marketplace
              </Typography>
              <Typography
                variant="h5"
                sx={{
                  mb: 4,
                  opacity: 0.9,
                  fontSize: { xs: '1.1rem', md: '1.5rem' }
                }}
              >
                Buy and sell within your campus community
              </Typography>
              <Box sx={{ display: 'flex', gap: 2, justifyContent: 'center', flexWrap: 'wrap' }}>
                <Button
                  variant="contained"
                  size="large"
                  onClick={() => navigate('/signup')}
                  sx={{
                    backgroundColor: 'white',
                    color: '#008080',
                    fontWeight: 'bold',
                    px: 4,
                    py: 1.5,
                    '&:hover': {
                      backgroundColor: '#f0f0f0'
                    }
                  }}
                >
                  Get Started
                </Button>
                <Button
                  variant="outlined"
                  size="large"
                  onClick={() => navigate('/login')}
                  sx={{
                    borderColor: 'white',
                    color: 'white',
                    fontWeight: 'bold',
                    px: 4,
                    py: 1.5,
                    '&:hover': {
                      borderColor: 'white',
                      backgroundColor: 'rgba(255, 255, 255, 0.1)'
                    }
                  }}
                >
                  Login
                </Button>
              </Box>
            </Box>
          </Container>
        </Box>
      )}

      {/* Only show marketplace section if authenticated */}
      {isAuthenticated() && (
      <Container maxWidth="lg" sx={{ py: 4 }}>
        <Box sx={{ mb: 3, display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: 2 }}>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
            <CategoryIcon sx={{ fontSize: 40, color: '#008080' }} />
            <Typography variant="h4" sx={{ color: '#008080', fontWeight: 'bold' }}>
              Marketplace
            </Typography>
          </Box>
          <Box sx={{ display: 'flex', gap: 1, alignItems: 'center' }}>
            <IconButton
              onClick={handleRefresh}
              disabled={refreshing}
              sx={{ color: '#008080' }}
            >
              {refreshing ? <CircularProgress size={20} /> : <Refresh />}
            </IconButton>
            <ToggleButtonGroup
              value={viewMode}
              exclusive
              onChange={(e, newMode) => newMode && setViewMode(newMode)}
              size="small"
            >
              <ToggleButton value="grid"><ViewModule /></ToggleButton>
              <ToggleButton value="list"><ViewList /></ToggleButton>
            </ToggleButtonGroup>
          </Box>
        </Box>

        {/* Only show error alert if authenticated */}
        {error && isAuthenticated() && (
          <Alert severity="error" onClose={() => setError(null)} sx={{ mb: 3 }}>
            {error}
          </Alert>
        )}

        {/* Search Bar */}
        <Paper elevation={2} sx={{ p: 2, mb: 3, borderRadius: 2 }}>
          <TextField
            fullWidth
            placeholder="Search Marketplace..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            InputProps={{
              startAdornment: (
                <InputAdornment position="start">
                  <Search />
                </InputAdornment>
              ),
              endAdornment: searchQuery && (
                <InputAdornment position="end">
                  <IconButton size="small" onClick={() => setSearchQuery('')}>
                    <Clear />
                  </IconButton>
                </InputAdornment>
              )
            }}
            sx={{ mb: 2 }}
          />

          {/* Quick Filter Chips */}
          <Box sx={{ display: 'flex', gap: 1, flexWrap: 'wrap', mb: 2 }}>
            <Chip
              label="Free"
              onClick={() => handleQuickFilter('free')}
              color={quickFilter === 'free' ? 'primary' : 'default'}
              variant={quickFilter === 'free' ? 'filled' : 'outlined'}
              size="small"
            />
            <Chip
              label="Under $50"
              onClick={() => handleQuickFilter('under50')}
              color={quickFilter === 'under50' ? 'primary' : 'default'}
              variant={quickFilter === 'under50' ? 'filled' : 'outlined'}
              size="small"
            />
            <Chip
              label="Today"
              onClick={() => handleQuickFilter('today')}
              color={quickFilter === 'today' ? 'primary' : 'default'}
              variant={quickFilter === 'today' ? 'filled' : 'outlined'}
              size="small"
            />
            {categories.slice(0, 3).map((cat) => (
              <Chip
                key={cat.id}
                label={cat.name}
                onClick={() => {
                  setCategory(category === cat.name ? '' : cat.name);
                  setQuickFilter(null);
                }}
                color={category === cat.name ? 'primary' : 'default'}
                variant={category === cat.name ? 'filled' : 'outlined'}
                size="small"
              />
            ))}
          </Box>

          {/* Advanced Filters Toggle */}
          <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
            <Button
              startIcon={<FilterList />}
              endIcon={showAdvancedFilters ? <ExpandLess /> : <ExpandMore />}
              onClick={() => setShowAdvancedFilters(!showAdvancedFilters)}
              size="small"
            >
              Filters
            </Button>
            <Button variant="outlined" size="small" onClick={handleClearFilters}>
              Clear All
            </Button>
          </Box>

          {/* Advanced Filters */}
          <Collapse in={showAdvancedFilters}>
            <Divider sx={{ my: 2 }} />
            <Box sx={{ display: 'flex', flexDirection: { xs: 'column', sm: 'row' }, gap: 2, pt: 2 }}>
              <FormControl sx={{ minWidth: 140 }}>
                <InputLabel>Category</InputLabel>
                <Select
                  value={category}
                  label="Category"
                  onChange={(e) => setCategory(e.target.value)}
                  size="small"
                >
                  <MenuItem value="">All Categories</MenuItem>
                  {categories.map((cat) => (
                    <MenuItem key={cat.id} value={cat.name}>
                      {cat.name}
                    </MenuItem>
                  ))}
                </Select>
              </FormControl>
              <FormControl sx={{ minWidth: 140 }}>
                <InputLabel>Condition</InputLabel>
                <Select
                  value={condition}
                  label="Condition"
                  onChange={(e) => setCondition(e.target.value)}
                  size="small"
                >
                  {conditionOptions.map((opt) => (
                    <MenuItem key={opt} value={opt}>{opt}</MenuItem>
                  ))}
                </Select>
              </FormControl>
              <FormControl sx={{ minWidth: 140 }}>
                <InputLabel>Date Posted</InputLabel>
                <Select
                  value={datePosted}
                  label="Date Posted"
                  onChange={(e) => setDatePosted(e.target.value)}
                  size="small"
                >
                  {datePostedOptions.map((opt) => (
                    <MenuItem key={opt.value} value={opt.value}>{opt.label}</MenuItem>
                  ))}
                </Select>
              </FormControl>
              <Box sx={{ minWidth: 200, display: 'flex', alignItems: 'center', gap: 1 }}>
                <Typography variant="body2" sx={{ minWidth: 50 }}>Price</Typography>
                <Slider
                  value={priceRange}
                  onChange={(_, newValue) => setPriceRange(newValue)}
                  valueLabelDisplay="auto"
                  min={0}
                  max={1500}
                  valueLabelFormat={(value) => `$${value}`}
                  size="small"
                />
              </Box>
              <FormControl sx={{ minWidth: 160 }}>
                <InputLabel>Sort By</InputLabel>
                <Select
                  value={sortBy}
                  label="Sort By"
                  onChange={(e) => setSortBy(e.target.value)}
                  size="small"
                >
                  {sortOptions.map((option) => (
                    <MenuItem key={option.value} value={option.value}>
                      {option.label}
                    </MenuItem>
                  ))}
                </Select>
              </FormControl>
            </Box>
          </Collapse>
        </Paper>

        {/* Results Count */}
        {!loading && (
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            {sortedListings.length} {sortedListings.length === 1 ? 'listing' : 'listings'} found
            {debouncedSearch && ` for "${debouncedSearch}"`}
          </Typography>
        )}

        {/* Loading State */}
        {loading && (
          <div className={viewMode === 'grid' ? styles.listingGrid : styles.listingList}>
            {[...Array(6)].map((_, i) => (
              <ListingSkeleton key={i} viewMode={viewMode} />
            ))}
          </div>
        )}

        {/* Listings Grid/List */}
        {!loading && sortedListings.length > 0 && (
          <div className={viewMode === 'grid' ? styles.listingGrid : styles.listingList}>
            {sortedListings.map((listing) => {
              return (
                <Paper
                  key={listing.id}
                  className={viewMode === 'grid' ? styles.listingCard : styles.listingCardList}
                  onClick={() => handleListingClick(listing.id)}
                  elevation={2}
                  sx={{
                    cursor: 'pointer',
                    transition: 'all 0.2s',
                    position: 'relative',
                    '&:hover': {
                      elevation: 4,
                      transform: 'translateY(-2px)'
                    }
                  }}
                >
                  <Box sx={{ position: 'relative' }}>
                    <Box sx={{ position: 'absolute', top: 8, right: 8, zIndex: 10, display: 'flex', gap: 0.5, backgroundColor: 'rgba(255, 255, 255, 0.9)', borderRadius: 1 }}>
                      <CartIcon listing={listing} showBadge={true} />
                      <FavoriteIcon listingId={listing.id} />
                    </Box>
                    <div 
                      className={viewMode === 'grid' ? styles.cardMedia : styles.cardMediaList}
                    >
                      {(listing.primaryImage || (listing.images && listing.images.length > 0)) ? (
                        <img src={listing.primaryImage || listing.images[0]} alt={listing.title} style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
                      ) : (
                        <CategoryIcon sx={{ fontSize: viewMode === 'grid' ? 60 : 40, color: '#008080' }} />
                      )}
                    </div>
                  </Box>
                  <div className={viewMode === 'grid' ? styles.cardContent : styles.cardContentList}>
                    <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 1 }}>
                      <Typography variant="h6" sx={{ fontWeight: 'bold', color: '#008080', flex: 1 }}>
                        {formatPrice(listing.price)}
                      </Typography>
                    </Box>
                    <Typography variant="subtitle1" sx={{ fontWeight: 600, mb: 0.5 }}>
                      {listing.title}
                    </Typography>
                    <Typography variant="body2" color="text.secondary" sx={{ mb: 1, display: '-webkit-box', WebkitLineClamp: 2, WebkitBoxOrient: 'vertical', overflow: 'hidden' }}>
                      {listing.description}
                    </Typography>
                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, flexWrap: 'wrap', mt: 'auto' }}>
                      <Chip
                        label={listing.categoryName || 'Uncategorized'}
                        size="small"
                        sx={{ backgroundColor: '#e3f2fd', color: '#008080', fontSize: '0.7rem' }}
                      />
                      <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
                        <Typography variant="caption" color="text.secondary">
                          {listing.sellerName || 'Unknown Seller'}
                        </Typography>
                      </Box>
                      <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5, ml: 'auto' }}>
                        <AccessTime sx={{ fontSize: 14, color: 'text.secondary' }} />
                        <Typography variant="caption" color="text.secondary">
                          {getTimeAgo(listing.createdAt)}
                        </Typography>
                      </Box>
                    </Box>
                  </div>
                </Paper>
              );
            })}
          </div>
        )}

        {/* Empty State */}
        {!loading && sortedListings.length === 0 && (
          <Paper sx={{ p: 6, textAlign: 'center' }}>
            <CategoryIcon sx={{ fontSize: 64, color: '#ccc', mb: 2 }} />
            <Typography variant="h5" sx={{ mb: 1, color: '#666' }}>
              No listings found
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
              {debouncedSearch || category || quickFilter
                ? 'Try adjusting your search or filters to find what you\'re looking for.'
                : 'Be the first to list an item!'}
            </Typography>
            {(debouncedSearch || category || quickFilter) && (
              <Button variant="contained" onClick={handleClearFilters} sx={{ backgroundColor: '#008080' }}>
                Clear Filters
              </Button>
            )}
          </Paper>
        )}
      </Container>
      )}
      
      {/* AI Chat Bot - only show if authenticated */}
      {isAuthenticated() && !loading && <AIChatBot listings={listings} />}
    </Box>
  );
}

export default HomePage;

