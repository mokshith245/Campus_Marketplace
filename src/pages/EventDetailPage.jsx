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
  CardMedia,
  IconButton,
  Tooltip
} from '@mui/material';
import {
  ArrowBack,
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

// Mock events data (same as EventsPage - in production, fetch from API)
const mockEvents = [
  {
    id: 1,
    title: 'Campus Career Fair',
    description: 'Join us for the annual campus career fair featuring top employers from various industries. Network with recruiters, learn about job opportunities, and get your resume reviewed. Open to all students and alumni.',
    fullDescription: 'Join us for the annual campus career fair featuring top employers from various industries. This is a great opportunity to:\n\n• Network with recruiters from leading companies\n• Learn about internships and full-time positions\n• Get your resume reviewed by professionals\n• Attend career workshops and panels\n• Connect with alumni in your field\n\nOpen to all students and alumni. Business casual attire recommended. Bring multiple copies of your resume.',
    location: 'Student Center',
    date: '2025-12-15',
    time: '10:00 AM - 4:00 PM',
    category: 'Career',
    image: null,
    organizer: 'Career Services',
    contactEmail: 'careerservices@university.edu',
    capacity: 500,
    registeredCount: 234
  },
  {
    id: 2,
    title: 'Hackathon 2025',
    description: '48-hour coding competition for students. Prizes and networking opportunities.',
    fullDescription: 'Join us for the biggest hackathon of the year! Teams of up to 4 members will work together to build innovative projects over 48 hours. Food, drinks, and snacks will be provided. Prizes for winners and lots of swag for all participants!',
    location: 'Engineering Building',
    date: '2025-12-20',
    time: '6:00 PM - 8:00 PM',
    category: 'Technology',
    image: null,
    organizer: 'Computer Science Department',
    contactEmail: 'csdept@university.edu',
    capacity: 200,
    registeredCount: 156
  },
  {
    id: 3,
    title: 'Art Exhibition Opening',
    description: 'Student art showcase featuring works from various departments.',
    fullDescription: 'Come celebrate the opening of our annual student art exhibition. Featuring paintings, sculptures, digital art, and mixed media works from talented students across all departments. Refreshments will be served.',
    location: 'Art Gallery',
    date: '2025-12-10',
    time: '5:00 PM - 8:00 PM',
    category: 'Arts',
    image: null,
    organizer: 'Art Department',
    contactEmail: 'artdept@university.edu',
    capacity: 100,
    registeredCount: 78
  }
];

const EventDetailPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated, user } = useAuth();
  const dispatch = useDispatch();
  const [event, setEvent] = useState(null);
  const [loading, setLoading] = useState(true);

  // Check if event is in cart and favorites (only if authenticated)
  const isInCartRaw = useSelector((state) => event ? selectIsInCart(state, event.id) : false);
  const isAuthenticatedUser = !!user;
  const isInCart = isAuthenticatedUser && isInCartRaw;
  const isFavorite = useSelector((state) => event ? selectIsFavorite(state, event.id) : false);

  useEffect(() => {
    const fetchEvent = async () => {
      try {
        setLoading(true);
        await new Promise(resolve => setTimeout(resolve, 500));
        // TODO: Replace with actual API call
        // const response = await api.get(`/events/${id}`);
        // setEvent(response.data);
        
        // Find event from mock data
        const foundEvent = mockEvents.find(e => e.id === parseInt(id));
        setEvent(foundEvent || null);
      } catch (error) {
        console.error('Error fetching event:', error);
        setEvent(null);
      } finally {
        setLoading(false);
      }
    };

    fetchEvent();
  }, [id]);

  const formatDate = (dateString) => {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', { 
      year: 'numeric', 
      month: 'long', 
      day: 'numeric',
      weekday: 'long'
    });
  };

  const handleAddToCart = (e) => {
    e.stopPropagation();
    
    if (!isAuthenticated()) {
      toast.info('Please log in to register for events');
      navigate('/login', { state: { from: `/events/${id}` } });
      return;
    }
    
    if (isInCart) {
      dispatch(removeFromCart(event.id));
      toast.success('Removed from cart');
    } else {
      dispatch(addToCart({ 
        id: event.id, 
        title: event.title, 
        price: 0, // Events might be free or have registration fees
        category: event.category,
        type: 'event'
      }));
      toast.success('Added to cart');
    }
  };

  const handleToggleFavorite = async (e) => {
    e.stopPropagation();
    
    if (!isAuthenticated()) {
      toast.info('Please log in to add favorites');
      navigate('/login', { state: { from: `/events/${id}` } });
      return;
    }
    
    try {
      await dispatch(toggleFavoriteAsync(event.id)).unwrap();
    } catch (error) {
      console.error('Failed to toggle favorite:', error);
    }
  };

  const handleRegister = () => {
    if (!isAuthenticated()) {
      toast.info('Please log in to register for events');
      navigate('/login', { state: { from: `/events/${id}` } });
      return;
    }
    
    // TODO: Implement event registration
    toast.success('Successfully registered for event!');
  };

  if (loading) {
    return (
      <Box sx={{ minHeight: '100vh', backgroundColor: '#f7f9fa' }}>
        <Navbar />
        <Container maxWidth="lg" sx={{ py: 4 }}>
          <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
            <Typography>Loading event details...</Typography>
          </Box>
        </Container>
      </Box>
    );
  }

  if (!event) {
    return (
      <Box sx={{ minHeight: '100vh', backgroundColor: '#f7f9fa' }}>
        <Navbar />
        <Container maxWidth="lg" sx={{ py: 4 }}>
          <Button
            startIcon={<ArrowBack />}
            onClick={() => navigate('/events')}
            sx={{ mb: 3 }}
          >
            Back to Events
          </Button>
          <Paper sx={{ p: 6, textAlign: 'center' }}>
            <Typography variant="h5" sx={{ mb: 2 }}>
              Event not found
            </Typography>
            <Typography variant="body2" color="text.secondary">
              The event you're looking for doesn't exist or has been removed.
            </Typography>
          </Paper>
        </Container>
      </Box>
    );
  }

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: '#f7f9fa' }}>
      <Navbar />
      <Container maxWidth="lg" sx={{ py: 4 }}>
        {/* Back Button */}
        <Button
          startIcon={<ArrowBack />}
          onClick={() => navigate('/events')}
          sx={{ mb: 3 }}
        >
          Back to Events
        </Button>

        <Grid container spacing={3}>
          {/* Event Image */}
          <Grid item xs={12} md={6}>
            <CardMedia
              sx={{
                height: 400,
                backgroundColor: '#008080',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                borderRadius: 2,
                overflow: 'hidden'
              }}
            >
              {event.image ? (
                <img 
                  src={event.image} 
                  alt={event.title} 
                  style={{ width: '100%', height: '100%', objectFit: 'cover' }}
                />
              ) : (
                <EventIcon sx={{ fontSize: 120, color: 'white', opacity: 0.7 }} />
              )}
            </CardMedia>
          </Grid>

          {/* Event Details */}
          <Grid item xs={12} md={6}>
            <Paper elevation={3} sx={{ p: 3, height: '100%' }}>
              <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 2 }}>
                <Box sx={{ flex: 1 }}>
                  <Typography variant="h4" sx={{ fontWeight: 'bold', color: '#008080', mb: 1 }}>
                    {event.title}
                  </Typography>
                  <Chip
                    label={event.category}
                    sx={{ backgroundColor: '#e3f2fd', color: '#008080' }}
                  />
                </Box>
                <Box sx={{ display: 'flex', gap: 1 }}>
                  <Tooltip title={isFavorite ? 'Remove from favorites' : 'Add to favorites'}>
                    <IconButton
                      onClick={handleToggleFavorite}
                      sx={{
                        color: isFavorite ? '#008080' : 'inherit',
                        '&:hover': { backgroundColor: 'rgba(0, 128, 128, 0.1)' }
                      }}
                    >
                      {isFavorite ? <Star /> : <StarBorder />}
                    </IconButton>
                  </Tooltip>
                  <Tooltip title={isInCart ? 'Remove from cart' : 'Add to cart'}>
                    <IconButton
                      onClick={handleAddToCart}
                      sx={{
                        color: isInCart ? '#008080' : 'inherit',
                        '&:hover': { backgroundColor: 'rgba(0, 128, 128, 0.1)' }
                      }}
                    >
                      {isInCart ? <ShoppingCart /> : <ShoppingCartOutlined />}
                    </IconButton>
                  </Tooltip>
                </Box>
              </Box>

              <Divider sx={{ my: 2 }} />

              {/* Event Info */}
              <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2, mb: 3 }}>
                <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                  <LocationOn sx={{ color: '#008080' }} />
                  <Typography variant="body1">
                    {event.location}
                  </Typography>
                </Box>
                <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                  <CalendarToday sx={{ color: '#008080' }} />
                  <Typography variant="body1">
                    {formatDate(event.date)}
                  </Typography>
                </Box>
                <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                  <AccessTime sx={{ color: '#008080' }} />
                  <Typography variant="body1">
                    {event.time}
                  </Typography>
                </Box>
                {event.organizer && (
                  <Box>
                    <Typography variant="body2" color="text.secondary">
                      Organized by: {event.organizer}
                    </Typography>
                  </Box>
                )}
                {event.capacity && (
                  <Box>
                    <Typography variant="body2" color="text.secondary">
                      {event.registeredCount || 0} / {event.capacity} registered
                    </Typography>
                  </Box>
                )}
              </Box>

              <Divider sx={{ my: 2 }} />

              {/* Action Buttons */}
              <Box sx={{ display: 'flex', gap: 2, flexWrap: 'wrap' }}>
                <Button
                  variant="contained"
                  size="large"
                  fullWidth
                  onClick={handleRegister}
                  sx={{
                    backgroundColor: '#008080',
                    '&:hover': { backgroundColor: '#006666' }
                  }}
                >
                  {isAuthenticated() ? 'Register for Event' : 'Login to Register'}
                </Button>
              </Box>
            </Paper>
          </Grid>

          {/* Full Description */}
          <Grid item xs={12}>
            <Paper elevation={2} sx={{ p: 3 }}>
              <Typography variant="h6" sx={{ fontWeight: 'bold', mb: 2, color: '#008080' }}>
                About This Event
              </Typography>
              <Typography variant="body1" sx={{ whiteSpace: 'pre-line' }}>
                {event.fullDescription || event.description}
              </Typography>
            </Paper>
          </Grid>
        </Grid>
      </Container>
    </Box>
  );
};

export default EventDetailPage;

