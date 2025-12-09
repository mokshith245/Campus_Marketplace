import { useState, useEffect, useRef } from 'react';
import {
  Box,
  Paper,
  TextField,
  IconButton,
  Typography,
  Avatar,
  Button,
  InputAdornment,
  CircularProgress,
  Chip,
  Alert,
  Divider,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogContentText,
  DialogActions
} from '@mui/material';
import {
  Send,
  ArrowBack,
  AttachMoney,
  CheckCircle,
  Event,
  Sell,
  Bookmark
} from '@mui/icons-material';
import { getConversationMessages, sendMessage, markMessagesAsRead } from '../../services/messageService';
import { useAuth } from '../../hooks/useAuth';
import { toast } from 'react-toastify';
import * as listingService from '../../services/listingService';
import { useNavigate } from 'react-router-dom';

const ConversationChat = ({ conversationId, listingId, otherUserId, otherUserName, listingTitle, listingImage, onClose }) => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [messages, setMessages] = useState([]);
  const [inputValue, setInputValue] = useState('');
  const [loading, setLoading] = useState(true);
  const [sending, setSending] = useState(false);
  const [referencedItems, setReferencedItems] = useState([]);
  const [listing, setListing] = useState(null);
  const [markSoldDialogOpen, setMarkSoldDialogOpen] = useState(false);
  const [markReservedDialogOpen, setMarkReservedDialogOpen] = useState(false);
  const messagesEndRef = useRef(null);
  const pollingIntervalRef = useRef(null);

  useEffect(() => {
    if (conversationId) {
      loadMessages();
      loadListing();
      
      // Set up polling for new messages (every 3 seconds)
      pollingIntervalRef.current = setInterval(() => {
        loadMessages(false); // Don't show loading indicator on polling
      }, 3000);

      // Mark messages as read when component mounts
      markMessagesAsRead(conversationId);
    }

    return () => {
      if (pollingIntervalRef.current) {
        clearInterval(pollingIntervalRef.current);
      }
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [conversationId]);

  // Load listing details
  const loadListing = async () => {
    try {
      // Try to get from service first
      let foundListing = await listingService.getListingById(listingId);
      
      // If not found, check mock listings
      if (!foundListing) {
        const mockListings = [
          {
            id: 1,
            title: 'Calculus Textbook',
            price: 45.99,
            sellerId: 1,
            sellerName: 'John Doe',
            status: 'ACTIVE'
          },
          {
            id: 2,
            title: 'MacBook Pro 13"',
            price: 899.99,
            sellerId: 2,
            sellerName: 'Jane Smith',
            status: 'SOLD'
          },
          {
            id: 3,
            title: 'Office Chair',
            price: 75.00,
            sellerId: 3,
            sellerName: 'Bob Johnson',
            status: 'ACTIVE'
          },
          {
            id: 4,
            title: 'Data Structures Book',
            price: 60.00,
            sellerId: 4,
            sellerName: 'Alice Williams',
            status: 'ACTIVE'
          },
          {
            id: 5,
            title: 'iPhone 12',
            price: 450.00,
            sellerId: 5,
            sellerName: 'Charlie Brown',
            status: 'ACTIVE'
          }
        ];
        foundListing = mockListings.find(l => l.id === parseInt(listingId));
      }
      
      setListing(foundListing);
    } catch (error) {
      console.error('Error loading listing:', error);
    }
  };

  // Load referenced items from cart and messages
  useEffect(() => {
    const items = [];
    
    // First, check if buyer has items in their cart that match this seller
    // In a real app, this would come from the backend based on buyer's cart
    // For now, we'll check localStorage cart and match by sellerId or listingId
    try {
      const cartItems = JSON.parse(localStorage.getItem('cart') || '[]');
      const currentListing = listing || { id: parseInt(listingId), sellerId: null };
      
      // Find items in cart that belong to the same seller or match this listing
      const matchingCartItems = cartItems.filter(item => {
        // Match by listing ID
        if (item.id === parseInt(listingId)) return true;
        // Match by seller ID (if available)
        if (currentListing.sellerId && item.sellerId === currentListing.sellerId) return true;
        return false;
      });
      
      matchingCartItems.forEach(item => {
        items.push({
          title: item.title || item.name || 'Item',
          price: item.price || 0,
          id: item.id,
          fromCart: true
        });
      });
    } catch (error) {
      console.error('Error loading cart items:', error);
    }
    
    // Also parse messages to extract referenced items (format: "– Item Name ($price)")
    if (messages.length > 0) {
      messages.forEach(msg => {
        const messageText = msg.message || msg.content || '';
        const itemMatches = messageText.match(/–\s*([^$]+)\s*\(?\$?(\d+\.?\d*)\)?/g);
        if (itemMatches) {
          itemMatches.forEach(match => {
            const parts = match.match(/–\s*([^$]+)\s*\(?\$?(\d+\.?\d*)\)?/);
            if (parts) {
              const itemTitle = parts[1].trim();
              const itemPrice = parseFloat(parts[2]) || 0;
              // Avoid duplicates
              if (!items.find(i => i.title === itemTitle && i.price === itemPrice)) {
                items.push({
                  title: itemTitle,
                  price: itemPrice,
                  fromMessage: true
                });
              }
            }
          });
        }
      });
    }
    
    // If no items found, use the current listing as default
    if (items.length === 0 && listingTitle) {
      referencedItems.push({
        title: listingTitle,
        price: listing?.price || 0,
        id: parseInt(listingId)
      });
    }
    
    setReferencedItems(items);
  }, [messages, listingTitle, listingId, listing]);

  // Check if current user is the seller
  const isSeller = () => {
    if (!user || !listing) return false;
    const currentUserId = user.userId || parseInt(localStorage.getItem('userId')) || 999;
    const listingSellerId = listing.sellerId;
    
    // Handle both string and number comparisons
    if (listingSellerId === undefined || listingSellerId === null) {
      return false;
    }
    
    return (
      currentUserId === listingSellerId || 
      currentUserId === parseInt(listingSellerId) ||
      currentUserId.toString() === listingSellerId.toString()
    );
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  const loadMessages = async (showLoading = true) => {
    try {
      if (showLoading) setLoading(true);
      const response = await getConversationMessages(conversationId, 0, 100);
      // Handle paginated response
      const data = response.content || response;
      setMessages(data);
      
      // Mark as read after loading
      markMessagesAsRead(conversationId);
    } catch (error) {
      console.error('Error loading messages:', error);
      if (showLoading) {
        toast.error('Failed to load messages');
      }
    } finally {
      if (showLoading) setLoading(false);
    }
  };

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  const handleSend = async () => {
    if (!inputValue.trim() || sending) return;

    const content = inputValue.trim();
    setInputValue('');
    setSending(true);

    try {
      // Get listingId from props or loaded listing
      const currentListingId = listingId || listing?.id;
      
      if (!currentListingId) {
        console.error('listingId is missing:', { conversationId, listingId, listing });
        toast.error('Cannot send message: listing information is missing');
        setInputValue(content);
        return;
      }

      const newMessage = await sendMessage(currentListingId, content);
      
      // Add message to local state immediately for instant UI update
      setMessages(prev => [...prev, newMessage]);
      
      // Reload messages to ensure sync with backend
      setTimeout(() => {
        loadMessages(false);
      }, 500);
    } catch (error) {
      console.error('Error sending message:', error);
      toast.error(error.response?.data?.message || 'Failed to send message');
      setInputValue(content); // Restore message on error
    } finally {
      setSending(false);
    }
  };

  const handleKeyPress = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSend();
    }
  };

  const formatTime = (timestamp) => {
    if (!timestamp) return 'Just now';
    const date = new Date(timestamp);
    const now = new Date();
    const diffMs = now - date;
    const diffMins = Math.floor(diffMs / 60000);
    const diffHours = Math.floor(diffMs / 3600000);
    const diffDays = Math.floor(diffMs / 86400000);

    if (diffMins < 1) return 'Just now';
    if (diffMins < 60) return `${diffMins}m ago`;
    if (diffHours < 24) return `${diffHours}h ago`;
    if (diffDays < 7) return `${diffDays}d ago`;
    return date.toLocaleDateString();
  };

  const handleMakeOffer = (offerPrice) => {
    if (!listing?.price) return;
    
    const discount = listing.price - offerPrice;
    const discountPercent = Math.round((discount / listing.price) * 100);
    const itemName = listingTitle || 'this item';
    
    const message = `Hi! I'm interested in ${itemName}. I can offer $${offerPrice.toFixed(2)} (${discountPercent}% off the listed price of $${listing.price.toFixed(2)}). Would this work for you?`;
    setInputValue(message);
  };

  // Seller quick actions
  const handleConfirmAvailability = () => {
    let message;
    if (referencedItems.length > 1) {
      const itemNames = referencedItems.map(item => `"${item.title}"`).join(', ');
      message = `Yes, ${itemNames} are all still available!`;
    } else if (referencedItems.length === 1) {
      message = `Yes, "${referencedItems[0].title}" is still available!`;
    } else {
      message = `Yes, ${listingTitle} is still available!`;
    }
    setInputValue(message);
  };

  const handleNegotiatePrice = () => {
    const totalPrice = referencedItems.reduce((sum, item) => sum + (item.price || 0), 0) || listing?.price || 0;
    const discountedPrice = totalPrice * 0.9;
    const discountPercent = Math.round((1 - discountedPrice / totalPrice) * 100);
    const itemText = referencedItems.length > 1 
      ? `these ${referencedItems.length} items` 
      : referencedItems.length === 1 
        ? `"${referencedItems[0].title}"` 
        : 'this item';
    const message = `I can offer ${itemText} for $${discountedPrice.toFixed(2)} (${discountPercent}% off). Would that work for you?`;
    setInputValue(message);
  };

  const handleProposeMeeting = () => {
    const message = `How about we meet on campus this week? I'm available most afternoons. What time works best for you?`;
    setInputValue(message);
  };

  const handleMarkAsReserved = async () => {
    if (!listing || !isSeller()) {
      toast.error('Only the seller can mark items as reserved');
      return;
    }

    try {
      // Update listing status to RESERVED using service
      await listingService.updateListingStatus(listing.id, 'RESERVED');
      setListing({ ...listing, status: 'RESERVED' });
      
      // Send message to buyer
      const message = `I've marked ${listingTitle} as reserved for you. Let's finalize the details!`;
      await sendMessage(listingId, message, 'SYSTEM');
      setInputValue('');
      
      // Reload messages
      setTimeout(() => {
        loadMessages(false);
      }, 500);
      
      toast.success('Item marked as reserved');
      setMarkReservedDialogOpen(false);
    } catch (error) {
      console.error('Error marking as reserved:', error);
      toast.error('Failed to mark item as reserved');
    }
  };

  const handleMarkAsSold = async () => {
    if (!listing || !isSeller()) {
      toast.error('Only the seller can mark items as sold');
      return;
    }

    try {
      // Mark listing as sold using service
      await listingService.markListingAsSold(listing.id);
      setListing({ ...listing, status: 'SOLD' });
      
      // Send message to buyer
      const message = `Great! I've marked ${listingTitle} as sold. Thanks for your purchase!`;
      await sendMessage(listingId, message, 'SYSTEM');
      setInputValue('');
      
      // Reload messages
      setTimeout(() => {
        loadMessages(false);
      }, 500);
      
      toast.success('Item marked as sold');
      setMarkSoldDialogOpen(false);
      
      // Navigate back after a delay (like Marketplace-UI)
      setTimeout(() => {
        navigate('/my-listings');
      }, 2000);
    } catch (error) {
      console.error('Error marking as sold:', error);
      toast.error('Failed to mark item as sold');
    }
  };

  if (loading) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', alignItems: 'center', p: 4 }}>
        <CircularProgress />
      </Box>
    );
  }

  return (
    <Box sx={{ height: '100%', display: 'flex', flexDirection: 'column', backgroundColor: '#ffffff', minHeight: 0 }}>
      {/* Header */}
      <Paper elevation={2} sx={{ p: 2, borderRadius: 0 }}>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
          {onClose && (
            <IconButton onClick={onClose} size="small">
              <ArrowBack />
            </IconButton>
          )}
          <Avatar sx={{ bgcolor: '#008080', width: 40, height: 40 }}>
            {otherUserName?.charAt(0).toUpperCase() || 'S'}
          </Avatar>
          <Box sx={{ flexGrow: 1 }}>
            <Typography variant="h6" sx={{ fontWeight: 'bold' }}>
              {otherUserName || 'Seller'}
            </Typography>
            <Typography variant="caption" color="text.secondary">
              {listingTitle} • ${listing?.price?.toFixed(2) || '0.00'}
            </Typography>
          </Box>
          {listing && listing.status === 'RESERVED' && (
            <Chip
              label="RESERVED"
              size="small"
              sx={{ backgroundColor: '#ff9800', color: 'white', fontWeight: 'bold' }}
            />
          )}
          {listing && listing.status === 'SOLD' && (
            <Chip
              label="SOLD"
              size="small"
              sx={{ backgroundColor: '#f44336', color: 'white', fontWeight: 'bold' }}
            />
          )}
        </Box>
      </Paper>

      {/* Seller Workflow: Referenced Items & Quick Actions */}
      {isSeller() && listing && listing.status !== 'SOLD' && (
        <Paper elevation={1} sx={{ p: 2, backgroundColor: '#f0f8ff', borderRadius: 0 }}>
          {referencedItems.length > 0 && (
            <Box sx={{ mb: 2 }}>
              <Typography variant="subtitle2" sx={{ fontWeight: 'bold', mb: 1, color: '#008080' }}>
                Items Referenced by Buyer:
              </Typography>
              <Box sx={{ display: 'flex', flexDirection: 'column', gap: 0.5 }}>
                {referencedItems.map((item, index) => (
                  <Box 
                    key={index} 
                    sx={{ 
                      display: 'flex', 
                      alignItems: 'center', 
                      gap: 1,
                      p: 1,
                      backgroundColor: 'white',
                      borderRadius: 1,
                      border: '1px solid #e0e0e0'
                    }}
                  >
                    <Typography variant="body2" sx={{ flex: 1, fontWeight: item.fromCart ? 'medium' : 'normal' }}>
                      • {item.title}
                    </Typography>
                    {item.price > 0 && (
                      <Typography variant="body2" sx={{ fontWeight: 'bold', color: '#008080', minWidth: '80px', textAlign: 'right' }}>
                        ${item.price.toFixed(2)}
                      </Typography>
                    )}
                    {item.fromCart && (
                      <Chip 
                        label="In Cart" 
                        size="small" 
                        sx={{ 
                          height: 20, 
                          fontSize: '0.65rem',
                          backgroundColor: '#4caf50',
                          color: 'white'
                        }} 
                      />
                    )}
                  </Box>
                ))}
                {referencedItems.length > 1 && (
                  <Box sx={{ mt: 1, pt: 1, borderTop: '1px solid #e0e0e0' }}>
                    <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <Typography variant="body2" sx={{ fontWeight: 'bold', color: '#008080' }}>
                        Total:
                      </Typography>
                      <Typography variant="body2" sx={{ fontWeight: 'bold', color: '#008080', fontSize: '1.1rem' }}>
                        ${referencedItems.reduce((sum, item) => sum + (item.price || 0), 0).toFixed(2)}
                      </Typography>
                    </Box>
                  </Box>
                )}
              </Box>
            </Box>
          )}
          
          <Divider sx={{ my: 2 }} />
          
          <Button
            fullWidth
            variant="contained"
            startIcon={<Sell />}
            onClick={() => setMarkSoldDialogOpen(true)}
            sx={{
              backgroundColor: '#4caf50',
              py: 1.5,
              '&:hover': {
                backgroundColor: '#45a049'
              }
            }}
          >
            Mark as Sold
          </Button>
        </Paper>
      )}

      {/* Status Alert */}
      {listing && listing.status === 'SOLD' && (
        <Alert severity="warning" sx={{ borderRadius: 0 }}>
          This item has been marked as sold. The conversation is now read-only.
        </Alert>
      )}
      {listing && listing.status === 'RESERVED' && (
        <Alert severity="info" sx={{ borderRadius: 0 }}>
          This item is reserved for this buyer.
        </Alert>
      )}

      {/* Messages Area */}
      <Box
        sx={{
          flexGrow: 1,
          overflowY: 'auto',
          p: 2,
          backgroundColor: '#f5f5f5'
        }}
      >
        {messages.length === 0 ? (
          <Box sx={{ textAlign: 'center', mt: 4 }}>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
              No messages yet. Start the conversation!
            </Typography>
            {listing?.price && !isSeller() && (
              <Box sx={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 2 }}>
                <Typography variant="subtitle2" sx={{ fontWeight: 'bold', color: '#008080' }}>
                  Make an Offer:
                </Typography>
                <Box sx={{ display: 'flex', gap: 1.5, flexWrap: 'wrap', justifyContent: 'center' }}>
                  <Button
                    variant="outlined"
                    startIcon={<AttachMoney />}
                    onClick={() => handleMakeOffer(listing.price * 0.85)}
                    sx={{ 
                      borderColor: '#008080', 
                      color: '#008080',
                      '&:hover': {
                        borderColor: '#006666',
                        backgroundColor: 'rgba(0, 128, 128, 0.1)'
                      }
                    }}
                  >
                    ${(listing.price * 0.85).toFixed(2)} (15% off)
                  </Button>
                  <Button
                    variant="outlined"
                    startIcon={<AttachMoney />}
                    onClick={() => handleMakeOffer(listing.price * 0.9)}
                    sx={{ 
                      borderColor: '#008080', 
                      color: '#008080',
                      '&:hover': {
                        borderColor: '#006666',
                        backgroundColor: 'rgba(0, 128, 128, 0.1)'
                      }
                    }}
                  >
                    ${(listing.price * 0.9).toFixed(2)} (10% off)
                  </Button>
                  <Button
                    variant="outlined"
                    startIcon={<AttachMoney />}
                    onClick={() => handleMakeOffer(listing.price * 0.95)}
                    sx={{ 
                      borderColor: '#008080', 
                      color: '#008080',
                      '&:hover': {
                        borderColor: '#006666',
                        backgroundColor: 'rgba(0, 128, 128, 0.1)'
                      }
                    }}
                  >
                    ${(listing.price * 0.95).toFixed(2)} (5% off)
                  </Button>
                </Box>
                <Typography variant="caption" color="text.secondary" sx={{ mt: 1 }}>
                  Or type a custom offer below
                </Typography>
              </Box>
            )}
            {listing?.price && isSeller() && (
              <Typography variant="body2" color="text.secondary">
                Waiting for buyer to start the conversation...
              </Typography>
            )}
          </Box>
        ) : (
          <>
            {messages.map((msg) => {
              const currentUserId = user?.userId || parseInt(localStorage.getItem('userId'));
              const isOwn = msg.senderId === currentUserId;
              return (
                <Box
                  key={msg.id}
                  sx={{
                    display: 'flex',
                    justifyContent: isOwn ? 'flex-end' : 'flex-start',
                    mb: 2
                  }}
                >
                  <Box
                    sx={{
                      maxWidth: '70%',
                      backgroundColor: isOwn ? '#008080' : 'white',
                      color: isOwn ? 'white' : 'text.primary',
                      p: 1.5,
                      borderRadius: 2,
                      boxShadow: 1
                    }}
                  >
                    <Typography variant="body2" sx={{ whiteSpace: 'pre-wrap', wordBreak: 'break-word' }}>
                      {msg.message}
                    </Typography>
                    <Typography
                      variant="caption"
                      sx={{
                        display: 'block',
                        mt: 0.5,
                        opacity: 0.7,
                        textAlign: 'right'
                      }}
                    >
                      {formatTime(msg.createdAt)}
                      {isOwn && (msg.isRead ? ' ✓✓' : ' ✓')}
                    </Typography>
                  </Box>
                </Box>
              );
            })}
            <div ref={messagesEndRef} />
          </>
        )}
      </Box>

      {/* Quick Offer Buttons - Shown when messages exist */}
      {listing?.price && messages.length > 0 && !isSeller() && listing && listing.status !== 'SOLD' && (
        <Box sx={{ px: 2, py: 1.5, backgroundColor: '#f9f9f9', borderTop: '1px solid #e0e0e0' }}>
          <Typography variant="caption" sx={{ fontWeight: 'bold', color: '#008080', mb: 1, display: 'block' }}>
            Quick Offers:
          </Typography>
          <Box sx={{ display: 'flex', gap: 1, flexWrap: 'wrap' }}>
            <Button
              size="small"
              variant="outlined"
              startIcon={<AttachMoney />}
              onClick={() => handleMakeOffer(listing.price * 0.85)}
              sx={{ 
                fontSize: '0.75rem',
                borderColor: '#008080',
                color: '#008080',
                '&:hover': {
                  borderColor: '#006666',
                  backgroundColor: 'rgba(0, 128, 128, 0.1)'
                }
              }}
            >
              ${(listing.price * 0.85).toFixed(2)} (15% off)
            </Button>
            <Button
              size="small"
              variant="outlined"
              startIcon={<AttachMoney />}
              onClick={() => handleMakeOffer(listing.price * 0.9)}
              sx={{ 
                fontSize: '0.75rem',
                borderColor: '#008080',
                color: '#008080',
                '&:hover': {
                  borderColor: '#006666',
                  backgroundColor: 'rgba(0, 128, 128, 0.1)'
                }
              }}
            >
              ${(listing.price * 0.9).toFixed(2)} (10% off)
            </Button>
            <Button
              size="small"
              variant="outlined"
              startIcon={<AttachMoney />}
              onClick={() => handleMakeOffer(listing.price * 0.95)}
              sx={{ 
                fontSize: '0.75rem',
                borderColor: '#008080',
                color: '#008080',
                '&:hover': {
                  borderColor: '#006666',
                  backgroundColor: 'rgba(0, 128, 128, 0.1)'
                }
              }}
            >
              ${(listing.price * 0.95).toFixed(2)} (5% off)
            </Button>
          </Box>
        </Box>
      )}

      {/* Input Area */}
      <Paper elevation={2} sx={{ p: 2, borderRadius: 0 }}>
        <TextField
          fullWidth
          placeholder={listing && listing.status === 'SOLD' ? 'This item has been sold. Conversation is read-only.' : 'Type your message...'}
          value={inputValue}
          onChange={(e) => setInputValue(e.target.value)}
          onKeyPress={handleKeyPress}
          disabled={sending || (listing && listing.status === 'SOLD')}
          size="small"
          multiline
          maxRows={4}
          InputProps={{
            endAdornment: (
              <InputAdornment position="end">
                <IconButton
                  onClick={handleSend}
                  disabled={!inputValue.trim() || sending}
                  color="primary"
                  edge="end"
                  sx={{ color: '#008080' }}
                >
                  {sending ? <CircularProgress size={20} /> : <Send />}
                </IconButton>
              </InputAdornment>
            )
          }}
        />
      </Paper>

      {/* Mark as Reserved Dialog */}
      <Dialog
        open={markReservedDialogOpen}
        onClose={() => setMarkReservedDialogOpen(false)}
      >
        <DialogTitle>Mark as Reserved?</DialogTitle>
        <DialogContent>
          <DialogContentText>
            Are you sure you want to mark "{listingTitle}" as reserved for {otherUserName}? This will indicate that you're holding the item for them.
          </DialogContentText>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setMarkReservedDialogOpen(false)}>Cancel</Button>
          <Button
            onClick={handleMarkAsReserved}
            variant="contained"
            sx={{
              backgroundColor: '#ff9800',
              '&:hover': {
                backgroundColor: '#f57c00'
              }
            }}
          >
            Mark as Reserved
          </Button>
        </DialogActions>
      </Dialog>

      {/* Mark as Sold Dialog */}
      <Dialog
        open={markSoldDialogOpen}
        onClose={() => setMarkSoldDialogOpen(false)}
      >
        <DialogTitle>Mark as Sold?</DialogTitle>
        <DialogContent>
          <DialogContentText>
            Are you sure? This item will no longer appear in search. The listing "{listingTitle}" will be marked as sold and removed from active listings. A confirmation message will be sent to {otherUserName}.
          </DialogContentText>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setMarkSoldDialogOpen(false)}>Cancel</Button>
          <Button
            onClick={handleMarkAsSold}
            variant="contained"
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
    </Box>
  );
};

export default ConversationChat;

