import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Box,
  Container,
  Typography,
  Paper,
  Grid,
  Card,
  CardContent,
  CardMedia,
  CardActions,
  Button,
  Chip,
  CircularProgress,
  IconButton,
  Tooltip
} from '@mui/material';
import {
  Event as EventIcon,
  LocationOn,
  CalendarToday,
  AccessTime,
  ShoppingCart,
  ShoppingCartOutlined,
  Star,
  StarBorder
} from '@mui/icons-material';
import Navbar from '../components/common/Navbar';
import { useAuth } from '../hooks/useAuth';
import { toast } from 'react-toastify';
import { useDispatch, useSelector } from 'react-redux';
import { addToCart, removeFromCart, selectIsInCart } from '../store/slices/cartSlice';
import { toggleFavoriteAsync, selectIsFavorite } from '../store/slices/favoritesSlice';

// Mock events data
const mockEvents = [
  {
    id: 1,
    title: 'Campus Career Fair',
    description: 'Join us for the annual campus career fair featuring top employers.',
    location: 'Student Center',
    date: '2025-12-15',
    time: '10:00 AM - 4:00 PM',
    category: 'Career',
    image: null
  },
  {
    id: 2,
    title: 'Hackathon 2025',
    description: '48-hour coding competition for students. Prizes and networking opportunities.',
    location: 'Engineering Building',
    date: '2025-12-20',
    time: '6:00 PM - 8:00 PM',
    category: 'Technology',
    image: null
  },
  {
    id: 3,
    title: 'Art Exhibition Opening',
    description: 'Student art showcase featuring works from various departments.',
    location: 'Art Gallery',
    date: '2025-12-10',
    time: '5:00 PM - 8:00 PM',
    category: 'Arts',
    image: null
  }
];

const EventsPage = () => {
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const dispatch = useDispatch();
  const [events, setEvents] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Simulate API call
    const fetchEvents = async () => {
      try {
        await new Promise(resolve => setTimeout(resolve, 800));
        // TODO: Replace with actual API call
        // const response = await api.get('/events');
        // setEvents(response.data);
        setEvents(mockEvents);
      } catch (error) {
        console.error('Error fetching events:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchEvents();
  }, []);

  const formatDate = (dateString) => {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', { 
      year: 'numeric', 
      month: 'long', 
      day: 'numeric' 
    });
  };

  const handleEventClick = (eventId) => {
    navigate(`/events/${eventId}`);
  };

  // Helper component for event cart icon
  const EventCartIcon = ({ event }) => {
    const { user } = useAuth();
    const isInCartRaw = useSelector((state) => selectIsInCart(state, event.id));
    // Only consider item in cart if user is authenticated
    const isAuthenticatedUser = !!user;
    const isInCart = isAuthenticatedUser && isInCartRaw;
    
    const handleAddToCart = (e) => {
      e.stopPropagation();
      
      if (!isAuthenticated()) {
        toast.info('Please log in to register for events');
        navigate('/login', { state: { from: `/events/${event.id}` } });
        return;
      }
      
      if (isInCart) {
        dispatch(removeFromCart(event.id));
        toast.success('Removed from cart');
      } else {
        dispatch(addToCart({ 
          id: event.id, 
          title: event.title, 
          price: 0,
          category: event.category,
          type: 'event'
        }));
        toast.success('Added to cart');
      }
    };

    return (
      <Tooltip title={isInCart ? 'Remove from cart' : 'Add to cart'}>
        <IconButton
          size="small"
          onClick={handleAddToCart}
          sx={{
            color: isInCart ? '#008080' : 'inherit',
            '&:hover': { backgroundColor: 'rgba(0, 128, 128, 0.1)' }
          }}
        >
          {isInCart ? <ShoppingCart fontSize="small" /> : <ShoppingCartOutlined fontSize="small" />}
        </IconButton>
      </Tooltip>
    );
  };

  // Helper component for event favorite icon
  const EventFavoriteIcon = ({ event }) => {
    const isFavorite = useSelector((state) => selectIsFavorite(state, event.id));
    
    const handleToggleFavorite = async (e) => {
      e.stopPropagation();
      
      if (!isAuthenticated()) {
        toast.info('Please log in to add favorites');
        navigate('/login', { state: { from: `/events/${event.id}` } });
        return;
      }
      
      try {
        await dispatch(toggleFavoriteAsync(event.id)).unwrap();
      } catch (error) {
        console.error('Failed to toggle favorite:', error);
      }
    };

    return (
      <Tooltip title={isFavorite ? 'Remove from favorites' : 'Add to favorites'}>
        <IconButton
          size="small"
          onClick={handleToggleFavorite}
          sx={{
            color: isFavorite ? '#008080' : 'inherit',
            '&:hover': { backgroundColor: 'rgba(0, 128, 128, 0.1)' }
          }}
        >
          {isFavorite ? <Star fontSize="small" /> : <StarBorder fontSize="small" />}
        </IconButton>
      </Tooltip>
    );
  };

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: '#f7f9fa' }}>
      <Navbar />
      <Container maxWidth="lg" sx={{ py: 4 }}>
        {/* Header */}
        <Box sx={{ mb: 4, textAlign: 'center' }}>
          <EventIcon sx={{ fontSize: 60, color: '#008080', mb: 2 }} />
          <Typography variant="h3" sx={{ color: '#008080', fontWeight: 'bold', mb: 2 }}>
            Campus Events
          </Typography>
          <Typography variant="body1" color="text.secondary">
            Discover upcoming events happening around campus
          </Typography>
        </Box>

        {/* Loading State */}
        {loading && (
          <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
            <CircularProgress sx={{ color: '#008080' }} />
          </Box>
        )}

        {/* Events Grid */}
        {!loading && events.length > 0 && (
          <Grid container spacing={3}>
            {events.map((event) => (
              <Grid item xs={12} sm={6} md={4} key={event.id}>
                <Card
                  elevation={2}
                  onClick={() => handleEventClick(event.id)}
                  sx={{
                    height: '100%',
                    display: 'flex',
                    flexDirection: 'column',
                    transition: 'all 0.2s',
                    cursor: 'pointer',
                    '&:hover': {
                      elevation: 4,
                      transform: 'translateY(-4px)'
                    }
                  }}
                >
                  <Box sx={{ position: 'relative' }}>
                    <CardMedia
                      sx={{
                        height: 200,
                        backgroundColor: '#008080',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center'
                      }}
                    >
                      {event.image ? (
                        <img 
                          src={event.image} 
                          alt={event.title} 
                          style={{ width: '100%', height: '100%', objectFit: 'cover' }}
                        />
                      ) : (
                        <EventIcon sx={{ fontSize: 80, color: 'white', opacity: 0.7 }} />
                      )}
                    </CardMedia>
                    <Box 
                      sx={{ 
                        position: 'absolute', 
                        top: 8, 
                        right: 8, 
                        zIndex: 10, 
                        display: 'flex', 
                        gap: 0.5, 
                        backgroundColor: 'rgba(255, 255, 255, 0.9)', 
                        borderRadius: 1 
                      }}
                    >
                      <EventCartIcon event={event} />
                      <EventFavoriteIcon event={event} />
                    </Box>
                  </Box>
                  <CardContent sx={{ flexGrow: 1 }}>
                    <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 1 }}>
                      <Typography variant="h6" sx={{ fontWeight: 'bold', color: '#008080', flex: 1 }}>
                        {event.title}
                      </Typography>
                      <Chip
                        label={event.category}
                        size="small"
                        sx={{ backgroundColor: '#e3f2fd', color: '#008080', ml: 1 }}
                      />
                    </Box>
                    <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
                      {event.description}
                    </Typography>
                    <Box sx={{ display: 'flex', flexDirection: 'column', gap: 1 }}>
                      <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                        <LocationOn sx={{ fontSize: 18, color: 'text.secondary' }} />
                        <Typography variant="body2" color="text.secondary">
                          {event.location}
                        </Typography>
                      </Box>
                      <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                        <CalendarToday sx={{ fontSize: 18, color: 'text.secondary' }} />
                        <Typography variant="body2" color="text.secondary">
                          {formatDate(event.date)}
                        </Typography>
                      </Box>
                      <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                        <AccessTime sx={{ fontSize: 18, color: 'text.secondary' }} />
                        <Typography variant="body2" color="text.secondary">
                          {event.time}
                        </Typography>
                      </Box>
                    </Box>
                  </CardContent>
                  <CardActions sx={{ p: 2, pt: 0 }}>
                    <Button
                      size="small"
                      variant="contained"
                      fullWidth
                      sx={{
                        backgroundColor: '#008080',
                        '&:hover': { backgroundColor: '#006666' }
                      }}
                      onClick={(e) => {
                        e.stopPropagation();
                        navigate(`/events/${event.id}`);
                      }}
                    >
                      View Details
                    </Button>
                  </CardActions>
                </Card>
              </Grid>
            ))}
          </Grid>
        )}

        {/* Empty State */}
        {!loading && events.length === 0 && (
          <Paper sx={{ p: 6, textAlign: 'center' }}>
            <EventIcon sx={{ fontSize: 64, color: '#ccc', mb: 2 }} />
            <Typography variant="h5" sx={{ mb: 1, color: '#666' }}>
              No events scheduled
            </Typography>
            <Typography variant="body2" color="text.secondary">
              Check back later for upcoming campus events.
            </Typography>
          </Paper>
        )}
      </Container>
    </Box>
  );
};

export default EventsPage;

