import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  AppBar,
  Toolbar,
  Typography,
  Button,
  Box,
  IconButton,
  Menu,
  MenuItem,
  Avatar,
  Badge
} from '@mui/material';
import MenuIcon from '@mui/icons-material/Menu';
import { Drawer, List, ListItem, ListItemIcon, ListItemText, Divider } from '@mui/material';
import { useTheme } from '@mui/material/styles';
import useMediaQuery from '@mui/material/useMediaQuery';
import { AccountCircle, Logout, Dashboard, AddBox, Star, Sell, Message, ShoppingBag, ShoppingCart, AdminPanelSettings, Notifications } from '@mui/icons-material';
import { useSelector, useDispatch } from 'react-redux';
import { selectCartItemCount } from '../../store/slices/cartSlice';
import { clearCart } from '../../store/slices/cartSlice';
import { clearFavorites } from '../../store/slices/favoritesSlice';
import { useAuth } from '../../hooks/useAuth';
import { getPendingListingsCount } from '../../services/adminService';
import { getUnreadCount } from '../../services/messageService';

const Navbar = () => {
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const { user, logout, isAuthenticated } = useAuth();
  const cartItemCount = useSelector(selectCartItemCount);
  const [anchorEl, setAnchorEl] = useState(null);
  const [pendingListingsCount, setPendingListingsCount] = useState(0);
  const [unreadMessagesCount, setUnreadMessagesCount] = useState(0);
  const [mobileOpen, setMobileOpen] = useState(false);
  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('sm'));

  const handleMenuOpen = (event) => {
    setAnchorEl(event.currentTarget);
  };

  const handleMenuClose = () => {
    setAnchorEl(null);
  };

  const toggleMobileDrawer = (open) => () => {
    setMobileOpen(open);
  };

  // Load pending listings count for admin
  useEffect(() => {
    if (user?.role === 'ADMIN' || user?.role === 'SUPER_ADMIN') {
      const loadPendingCount = async () => {
        try {
          const count = await getPendingListingsCount();
          setPendingListingsCount(count);
        } catch (error) {
          console.error('Error loading pending listings count:', error);
        }
      };
      loadPendingCount();
      // Poll every 10 seconds for new pending listings
      const interval = setInterval(loadPendingCount, 10000);
      return () => clearInterval(interval);
    }
  }, [user]);

  // Load unread messages count
  useEffect(() => {
    if (isAuthenticated()) {
      const loadUnreadCount = async () => {
        try {
          const count = await getUnreadCount();
          setUnreadMessagesCount(count);
        } catch (error) {
          console.error('Error loading unread messages count:', error);
        }
      };
      loadUnreadCount();
      // Poll every 5 seconds for new messages
      const interval = setInterval(loadUnreadCount, 5000);
      return () => clearInterval(interval);
    }
  }, [isAuthenticated, user]);

  const handleLogout = async () => {
    // Clear cart and favorites from Redux store
    dispatch(clearCart());
    dispatch(clearFavorites());
    // Clear localStorage for cart and favorites
    localStorage.removeItem('cart');
    localStorage.removeItem('favorites');
    // Call auth logout to clear auth data
    await logout();
    handleMenuClose();
    // Navigate to login page
    navigate('/login');
  };

  return (
    <AppBar position="static" sx={{ backgroundColor: '#008080' }}>
      <Toolbar>
        <Box
          sx={{
            display: 'flex',
            alignItems: 'center',
            gap: 1,
            flexGrow: 0,
            mr: 4,
            cursor: 'pointer'
          }}
          onClick={() => navigate('/')}
        >
          <ShoppingBag sx={{ fontSize: 28 }} />
          <Typography variant="h6" component="div">
            Campus Marketplace
          </Typography>
        </Box>

        <Box sx={{ flexGrow: 1 }} />

        {/* Mobile: show hamburger that opens a Drawer containing nav items */}
        {isMobile ? (
          <>
            <IconButton color="inherit" onClick={toggleMobileDrawer(true)}>
              <MenuIcon />
            </IconButton>
            <Drawer anchor="right" open={mobileOpen} onClose={toggleMobileDrawer(false)}>
              <Box sx={{ width: 260 }} role="presentation" onClick={toggleMobileDrawer(false)} onKeyDown={toggleMobileDrawer(false)}>
                <List>
                  {isAuthenticated() ? (
                    <>
                      <ListItem button onClick={() => navigate('/listings/create')}>
                        <ListItemIcon><AddBox /></ListItemIcon>
                        <ListItemText primary="Sell Item" />
                      </ListItem>
                      <ListItem button onClick={() => navigate('/favorites')}>
                        <ListItemIcon><Star /></ListItemIcon>
                        <ListItemText primary="Favorites" />
                      </ListItem>
                      <ListItem button onClick={() => navigate('/my-listings')}>
                        <ListItemIcon><Sell /></ListItemIcon>
                        <ListItemText primary="My Listings" />
                      </ListItem>
                      <ListItem button onClick={() => navigate('/messages')}>
                        <ListItemIcon>
                          <Badge badgeContent={unreadMessagesCount} color="error">
                            <Message />
                          </Badge>
                        </ListItemIcon>
                        <ListItemText primary="Messages" />
                      </ListItem>
                      <ListItem button onClick={() => navigate('/cart')}>
                        <ListItemIcon>
                          <Badge badgeContent={cartItemCount} color="error">
                            <ShoppingCart />
                          </Badge>
                        </ListItemIcon>
                        <ListItemText primary="Cart" />
                      </ListItem>
                      {(user?.role === 'ADMIN' || user?.role === 'SUPER_ADMIN') && (
                        <>
                          <Divider />
                          <ListItem button onClick={() => navigate('/admin')}>
                            <ListItemIcon>
                              <Badge badgeContent={pendingListingsCount} color="error">
                                <Notifications />
                              </Badge>
                            </ListItemIcon>
                            <ListItemText primary="Admin Panel" />
                          </ListItem>
                        </>
                      )}
                      <Divider />
                      <ListItem>
                        <ListItemIcon>
                          {user?.firstName ? (
                            <Avatar sx={{ width: 32, height: 32, bgcolor: '#006666' }}>{user.firstName.charAt(0).toUpperCase()}</Avatar>
                          ) : (
                            <AccountCircle />
                          )}
                        </ListItemIcon>
                        <ListItemText primary={`${user?.firstName || ''} ${user?.lastName || ''}`} secondary={user?.email} />
                      </ListItem>
                      <ListItem button onClick={handleLogout}>
                        <ListItemIcon><Logout /></ListItemIcon>
                        <ListItemText primary="Logout" />
                      </ListItem>
                    </>
                  ) : (
                    <>
                      <ListItem button onClick={() => navigate('/login')}>
                        <ListItemIcon><AccountCircle /></ListItemIcon>
                        <ListItemText primary="Login" />
                      </ListItem>
                      <ListItem button onClick={() => navigate('/signup')}>
                        <ListItemIcon><Dashboard /></ListItemIcon>
                        <ListItemText primary="Sign Up" />
                      </ListItem>
                    </>
                  )}
                </List>
              </Box>
            </Drawer>
          </>
        ) : (
          /* Desktop: keep full horizontal menu */
          <>
            {isAuthenticated() ? (
              <>
                <Button
                  color="inherit"
                  startIcon={<AddBox />}
                  onClick={() => navigate('/listings/create')}
                  sx={{ mr: 2 }}
                >
                  Sell Item
                </Button>
                <Button
                  color="inherit"
                  startIcon={<Star />}
                  onClick={() => navigate('/favorites')}
                  sx={{ mr: 2 }}
                >
                  Favorites
                </Button>
                <Button
                  color="inherit"
                  startIcon={<Sell />}
                  onClick={() => navigate('/my-listings')}
                  sx={{ mr: 2 }}
                >
                  My Listings
                </Button>
                <Button
                  color="inherit"
                  startIcon={
                    <Badge badgeContent={unreadMessagesCount} color="error">
                      <Message />
                    </Badge>
                  }
                  onClick={() => navigate('/messages')}
                  sx={{ mr: 2 }}
                >
                  Messages
                </Button>
                <IconButton
                  color="inherit"
                  onClick={() => navigate('/cart')}
                  sx={{ mr: 2 }}
                >
                  <Badge badgeContent={cartItemCount} color="error">
                    <ShoppingCart />
                  </Badge>
                </IconButton>
                {(user?.role === 'ADMIN' || user?.role === 'SUPER_ADMIN') && (
                  <Button
                    color="inherit"
                    startIcon={
                      <Badge badgeContent={pendingListingsCount} color="error">
                        <AdminPanelSettings />
                      </Badge>
                    }
                    onClick={() => navigate('/admin')}
                    sx={{ mr: 2 }}
                  >
                    Admin Panel
                  </Button>
                )}
                <Button
                  color="inherit"
                  startIcon={<Dashboard />}
                  onClick={() => navigate('/dashboard')}
                  sx={{ mr: 2 }}
                >
                  Dashboard
                </Button>
                <IconButton
                  size="large"
                  edge="end"
                  onClick={handleMenuOpen}
                  color="inherit"
                >
                  {user?.firstName ? (
                    <Avatar sx={{ width: 32, height: 32, bgcolor: '#006666' }}>
                      {user.firstName.charAt(0).toUpperCase()}
                    </Avatar>
                  ) : (
                    <AccountCircle />
                  )}
                </IconButton>
                <Menu
                  anchorEl={anchorEl}
                  open={Boolean(anchorEl)}
                  onClose={handleMenuClose}
                >
                  <MenuItem disabled>
                    <Typography variant="body2">
                      {user?.firstName} {user?.lastName}
                    </Typography>
                  </MenuItem>
                  <MenuItem disabled>
                    <Typography variant="caption" color="text.secondary">
                      {user?.email}
                    </Typography>
                  </MenuItem>
                  <MenuItem onClick={handleLogout}>
                    <Logout sx={{ mr: 1 }} fontSize="small" />
                    Logout
                  </MenuItem>
                </Menu>
              </>
            ) : (
              <>
                <Button color="inherit" onClick={() => navigate('/login')}>
                  Login
                </Button>
                <Button
                  color="inherit"
                  variant="outlined"
                  onClick={() => navigate('/signup')}
                  sx={{ ml: 1 }}
                >
                  Sign Up
                </Button>
              </>
            )}
          </>
        )}
      </Toolbar>
    </AppBar>
  );
};

export default Navbar;
