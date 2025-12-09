import { useState, useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import {
  Box,
  Container,
  Paper,
  Typography,
  Grid,
  Card,
  CardContent,
  Chip,
  Divider,
  Alert,
  Button,
  Tabs,
  Tab
} from '@mui/material';
import {
  ShoppingBag,
  ArrowBack,
  Category as CategoryIcon,
  LocationOn,
  CheckCircle,
  Pending,
  LocalShipping
} from '@mui/icons-material';
import Navbar from '../components/common/Navbar';
import { useAuth } from '../hooks/useAuth';
import { toast } from 'react-toastify';

// Mock orders data
const mockOrders = [
  {
    id: 1,
    orderNumber: 'ORD-001',
    items: [
      {
        id: 2,
        title: 'MacBook Pro 13"',
        price: 899.99,
        quantity: 1,
        category: 'Electronics'
      }
    ],
    total: 899.99,
    status: 'PENDING',
    createdAt: '2025-11-18',
    sellerName: 'Jane Smith',
    sellerEmail: 'jane.smith@university.edu'
  },
  {
    id: 2,
    orderNumber: 'ORD-002',
    items: [
      {
        id: 4,
        title: 'Data Structures Book',
        price: 60.00,
        quantity: 1,
        category: 'Textbooks'
      }
    ],
    total: 60.00,
    status: 'FULFILLED',
    createdAt: '2025-11-10',
    fulfilledAt: '2025-11-12',
    sellerName: 'Alice Williams',
    sellerEmail: 'alice.williams@university.edu'
  }
];

const OrdersPage = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const { user } = useAuth();
  const [orders, setOrders] = useState([]);
  const [tabValue, setTabValue] = useState(0);

  useEffect(() => {
    // If coming from checkout, add new order
    if (location.state?.cartItems) {
      const newOrder = {
        id: Date.now(),
        orderNumber: `ORD-${String(Date.now()).slice(-6)}`,
        items: location.state.cartItems.map(item => ({
          id: item.id,
          title: item.title,
          price: item.price,
          quantity: 1,
          category: item.category
        })),
        total: location.state.cartTotal,
        status: 'PENDING',
        createdAt: new Date().toISOString().split('T')[0],
        sellerName: 'Multiple Sellers',
        sellerEmail: ''
      };
      setOrders([newOrder, ...mockOrders]);
      // Clear state
      window.history.replaceState({}, document.title);
    } else {
      setOrders(mockOrders);
    }
  }, [location.state]);

  const handleTabChange = (event, newValue) => {
    setTabValue(newValue);
  };

  const formatPrice = (price) => {
    return `$${price.toFixed(2)}`;
  };

  const formatDate = (dateString) => {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' });
  };

  const getStatusColor = (status) => {
    switch (status) {
      case 'FULFILLED':
        return 'success';
      case 'PENDING':
        return 'warning';
      case 'CANCELLED':
        return 'error';
      default:
        return 'default';
    }
  };

  const getStatusIcon = (status) => {
    switch (status) {
      case 'FULFILLED':
        return <CheckCircle />;
      case 'PENDING':
        return <Pending />;
      case 'CANCELLED':
        return <CheckCircle />;
      default:
        return <LocalShipping />;
    }
  };

  const filteredOrders = tabValue === 0 
    ? orders 
    : orders.filter(order => 
        tabValue === 1 ? order.status === 'PENDING' : order.status === 'FULFILLED'
      );

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: '#f7f9fa' }}>
      <Navbar />
      <Container maxWidth="lg" sx={{ py: 4 }}>
        {/* Header */}
        <Box sx={{ mb: 4, display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: 2 }}>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
            <ShoppingBag sx={{ fontSize: 40, color: '#008080' }} />
            <Typography variant="h4" sx={{ color: '#008080', fontWeight: 'bold' }}>
              My Orders
            </Typography>
          </Box>
          <Button
            variant="outlined"
            startIcon={<ArrowBack />}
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

        {/* Tabs */}
        <Paper elevation={2} sx={{ mb: 3 }}>
          <Tabs value={tabValue} onChange={handleTabChange} sx={{ borderBottom: 1, borderColor: 'divider' }}>
            <Tab label={`All Orders (${orders.length})`} />
            <Tab label={`Pending (${orders.filter(o => o.status === 'PENDING').length})`} />
            <Tab label={`Fulfilled (${orders.filter(o => o.status === 'FULFILLED').length})`} />
          </Tabs>
        </Paper>

        {/* Orders List */}
        {filteredOrders.length === 0 ? (
          <Paper sx={{ p: 4, textAlign: 'center' }}>
            <ShoppingBag sx={{ fontSize: 60, color: '#ccc', mb: 2 }} />
            <Alert severity="info" sx={{ mb: 2 }}>
              {tabValue === 0 
                ? 'You have no orders yet. Start shopping to place your first order!'
                : tabValue === 1
                ? 'You have no pending orders.'
                : 'You have no fulfilled orders.'}
            </Alert>
            <Button
              variant="contained"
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
          <Grid container spacing={3}>
            {filteredOrders.map((order) => (
              <Grid item xs={12} key={order.id}>
                <Card elevation={3}>
                  <CardContent>
                    <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 2, flexWrap: 'wrap', gap: 2 }}>
                      <Box>
                        <Typography variant="h6" sx={{ fontWeight: 'bold', mb: 0.5 }}>
                          {order.orderNumber}
                        </Typography>
                        <Typography variant="body2" color="text.secondary">
                          Placed on {formatDate(order.createdAt)}
                        </Typography>
                        {order.fulfilledAt && (
                          <Typography variant="body2" color="text.secondary">
                            Fulfilled on {formatDate(order.fulfilledAt)}
                          </Typography>
                        )}
                      </Box>
                      <Chip
                        icon={getStatusIcon(order.status)}
                        label={order.status}
                        color={getStatusColor(order.status)}
                        sx={{ fontWeight: 'bold' }}
                      />
                    </Box>

                    <Divider sx={{ my: 2 }} />

                    {/* Order Items */}
                    <Box sx={{ mb: 2 }}>
                      {order.items.map((item, index) => (
                        <Box key={index} sx={{ mb: 2, display: 'flex', gap: 2 }}>
                          <Box sx={{ 
                            width: 80, 
                            height: 80, 
                            backgroundColor: '#e0e0e0', 
                            borderRadius: 1,
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center'
                          }}>
                            <CategoryIcon sx={{ fontSize: 40, color: '#008080' }} />
                          </Box>
                          <Box sx={{ flex: 1 }}>
                            <Typography variant="subtitle1" sx={{ fontWeight: 'bold' }}>
                              {item.title}
                            </Typography>
                            <Typography variant="body2" color="text.secondary">
                              {item.category} • Qty: {item.quantity}
                            </Typography>
                            <Typography variant="h6" sx={{ color: '#008080', fontWeight: 'bold', mt: 0.5 }}>
                              {formatPrice(item.price)}
                            </Typography>
                          </Box>
                        </Box>
                      ))}
                    </Box>

                    <Divider sx={{ my: 2 }} />

                    {/* Order Summary */}
                    <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 2 }}>
                      <Box>
                        <Typography variant="body2" color="text.secondary">
                          Seller: {order.sellerName}
                        </Typography>
                        {order.sellerEmail && (
                          <Typography variant="body2" color="text.secondary">
                            {order.sellerEmail}
                          </Typography>
                        )}
                      </Box>
                      <Typography variant="h5" sx={{ fontWeight: 'bold', color: '#008080' }}>
                        Total: {formatPrice(order.total)}
                      </Typography>
                    </Box>

                    {order.status === 'PENDING' && (
                      <Box sx={{ mt: 2, display: 'flex', gap: 1 }}>
                        <Button
                          variant="outlined"
                          size="small"
                          onClick={() => {
                            // TODO: Contact seller functionality
                            toast.info('Contact seller functionality coming soon');
                          }}
                          sx={{
                            borderColor: '#008080',
                            color: '#008080',
                            '&:hover': {
                              borderColor: '#006666',
                              backgroundColor: 'rgba(0, 128, 128, 0.1)',
                            }
                          }}
                        >
                          Contact Seller
                        </Button>
                      </Box>
                    )}
                  </CardContent>
                </Card>
              </Grid>
            ))}
          </Grid>
        )}
      </Container>
    </Box>
  );
};

export default OrdersPage;

