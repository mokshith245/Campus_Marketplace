import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Box,
  Container,
  Paper,
  Typography,
  List,
  ListItem,
  ListItemAvatar,
  ListItemText,
  Avatar,
  Badge,
  Chip,
  Alert,
  CircularProgress,
  Divider,
  Button
} from '@mui/material';
import { Message as MessageIcon } from '@mui/icons-material';
import Navbar from '../components/common/Navbar';
import { getConversations } from '../services/messageService';
import { toast } from 'react-toastify';

const ConversationsPage = () => {
  const navigate = useNavigate();
  const [conversations, setConversations] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadConversations();
    
    // Poll for new conversations every 5 seconds
    const interval = setInterval(() => {
      loadConversations(false);
    }, 5000);

    return () => clearInterval(interval);
  }, []);

  const loadConversations = async (showLoading = true) => {
    try {
      if (showLoading) setLoading(true);
      const response = await getConversations(0, 50);
      // Handle paginated response
      const data = response.content || response;
      setConversations(data);
    } catch (error) {
      console.error('Error loading conversations:', error);
      // Check if it's a 404 or 500 (feature not implemented)
      if (error.response?.status === 404 || error.response?.status === 500) {
        setConversations([]);
      } else {
        toast.error('Failed to load conversations');
      }
    } finally {
      if (showLoading) setLoading(false);
    }
  };

  const handleConversationClick = (conversation) => {
    // Get current user ID from localStorage
    const currentUserId = parseInt(localStorage.getItem('userId'));
    
    // Determine who the "other" user is
    const isCurrentUserBuyer = currentUserId === conversation.buyerId;
    const otherUserId = isCurrentUserBuyer ? conversation.sellerId : conversation.buyerId;
    const otherUserName = isCurrentUserBuyer ? conversation.sellerName : conversation.buyerName;
    
    navigate(`/messages/${conversation.id}`, {
      state: {
        conversationId: conversation.id,
        otherUserId,
        otherUserName,
        listingId: conversation.listingId,
        listingTitle: conversation.listingTitle,
        listingImage: conversation.listingImage
      }
    });
  };

  const formatTime = (timestamp) => {
    if (!timestamp) return '';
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

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: '#ffffff' }}>
      <Navbar />
      <Container maxWidth="md" sx={{ py: 4 }}>
        {/* Header */}
        <Box sx={{ mb: 4, display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: 2 }}>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
            <MessageIcon sx={{ fontSize: 40, color: '#008080' }} />
            <Typography variant="h4" sx={{ color: '#008080', fontWeight: 'bold' }}>
              Messages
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

        {/* Conversations List */}
        <Paper elevation={3} sx={{ borderRadius: 2, overflow: 'hidden' }}>
          {loading ? (
            <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}>
              <CircularProgress />
            </Box>
          ) : conversations.length === 0 ? (
            <Box sx={{ p: 4, textAlign: 'center' }}>
              <MessageIcon sx={{ fontSize: 60, color: '#ccc', mb: 2 }} />
              <Alert severity="info">
                You don't have any conversations yet. Start chatting with sellers from listing pages!
              </Alert>
            </Box>
          ) : (
            <List>
              {conversations.map((conversation, index) => {
                // Get current user ID to determine who the "other" user is
                const currentUserId = parseInt(localStorage.getItem('userId'));
                const isCurrentUserBuyer = currentUserId === conversation.buyerId;
                const otherUserName = isCurrentUserBuyer ? conversation.sellerName : conversation.buyerName;
                
                return (
                  <Box key={conversation.id}>
                    <ListItem
                      button
                      onClick={() => handleConversationClick(conversation)}
                      sx={{
                        py: 2,
                        '&:hover': {
                          backgroundColor: '#f5f5f5'
                        }
                      }}
                    >
                      <ListItemAvatar sx={{ minWidth: 80 }}>
                        <Avatar sx={{ bgcolor: '#008080', width: 56, height: 56 }}>
                          {otherUserName?.charAt(0).toUpperCase() || 'U'}
                        </Avatar>
                      </ListItemAvatar>
                      <ListItemText
                        primary={
                          <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 0.5 }}>
                            <Typography variant="subtitle1" sx={{ fontWeight: conversation.unreadCount > 0 ? 'bold' : 'normal' }}>
                              {otherUserName}
                            </Typography>
                            {conversation.unreadCount > 0 && (
                              <Chip
                                label={conversation.unreadCount}
                                size="small"
                                color="error"
                                sx={{ height: 20, fontSize: '0.7rem' }}
                              />
                            )}
                          </Box>
                        }
                        secondary={
                          <Box>
                            <Typography
                              variant="body2"
                              color="text.secondary"
                              sx={{
                                overflow: 'hidden',
                                textOverflow: 'ellipsis',
                                display: '-webkit-box',
                                WebkitLineClamp: 1,
                                WebkitBoxOrient: 'vertical',
                                mb: 0.5,
                                fontWeight: conversation.unreadCount > 0 ? 'medium' : 'normal'
                              }}
                            >
                              {conversation.lastMessage || 'No messages yet'}
                            </Typography>
                            <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                              <Typography variant="caption" color="text.secondary">
                                {conversation.listingTitle}
                              </Typography>
                              <Typography variant="caption" color="text.secondary">
                                {formatTime(conversation.updatedAt)}
                              </Typography>
                            </Box>
                          </Box>
                        }
                      />
                    </ListItem>
                    {index < conversations.length - 1 && <Divider />}
                  </Box>
                );
              })}
            </List>
          )}
        </Paper>
      </Container>
    </Box>
  );
};

export default ConversationsPage;

