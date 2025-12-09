import { useState, useRef, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Box,
  Paper,
  TextField,
  IconButton,
  Typography,
  Avatar,
  Collapse,
  Fab,
  InputAdornment,
  CircularProgress,
  List,
  ListItem,
  ListItemAvatar,
  Button,
  Chip
} from '@mui/material';
import {
  Send,
  Chat as ChatIcon,
  Close,
  SmartToy,
  Person
} from '@mui/icons-material';
import { parseSearchQuery } from '../../services/chatService';

const AIChatBot = ({ listings = [] }) => {
  const navigate = useNavigate();
  const [isOpen, setIsOpen] = useState(false);
  const [messages, setMessages] = useState([
    {
      id: 1,
      type: 'bot',
      content: "Hi! I'm your shopping assistant. Ask me anything like 'Do you have a used textbook for CMPE 202?' and I'll help you find it!",
      timestamp: new Date()
    }
  ]);
  const [inputValue, setInputValue] = useState('');
  const [isTyping, setIsTyping] = useState(false);
  const messagesEndRef = useRef(null);
  const inputRef = useRef(null);

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  useEffect(() => {
    if (isOpen && inputRef.current) {
      inputRef.current.focus();
    }
  }, [isOpen]);

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  const handleSend = async () => {
    if (!inputValue.trim() || isTyping) return;

    const userMessage = {
      id: messages.length + 1,
      type: 'user',
      content: inputValue.trim(),
      timestamp: new Date()
    };

    setMessages(prev => [...prev, userMessage]);
    setInputValue('');
    setIsTyping(true);

    try {
      // Parse the query using AI and get results from backend
      const response = await parseSearchQuery(userMessage.content, listings);
      
      // Add AI response
      const botMessage = {
        id: messages.length + 2,
        type: 'bot',
        content: response.aiResponse,
        timestamp: new Date(),
        results: response.results?.slice(0, 5) || [], // Limit to 5 results for display
        totalResults: response.totalResults || 0
      };

      setMessages(prev => [...prev, botMessage]);
    } catch (error) {
      console.error('Error processing chatbot request:', error);
      const errorMessage = {
        id: messages.length + 2,
        type: 'bot',
        content: "Sorry, I encountered an error processing your request. Please try again or browse the listings manually.",
        timestamp: new Date()
      };
      setMessages(prev => [...prev, errorMessage]);
    } finally {
      setIsTyping(false);
    }
  };

  const handleKeyPress = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSend();
    }
  };

  const handleListingClick = (listingId) => {
    navigate(`/listings/${listingId}`);
    setIsOpen(false); // Close chat when navigating
  };

  return (
    <>
      {/* Floating Action Button */}
      <Fab
        aria-label="chat"
        onClick={() => setIsOpen(!isOpen)}
        sx={{
          position: 'fixed',
          bottom: { xs: 16, sm: 24 },
          right: { xs: 16, sm: 24 },
          zIndex: 1000,
          backgroundColor: '#008080',
          color: '#FFFFFF',
          boxShadow: '0 2px 8px rgba(0,0,0,0.15)',
          width: { xs: 48, sm: 56 },
          height: { xs: 48, sm: 56 },
          '&:hover': {
            backgroundColor: '#006666',
            boxShadow: '0 4px 12px rgba(0,0,0,0.2)',
          },
          '&:active': {
            boxShadow: '0 1px 4px rgba(0,0,0,0.15)',
          }
        }}
      >
        {isOpen ? <Close sx={{ fontSize: { xs: 24, sm: 28 } }} /> : <ChatIcon sx={{ fontSize: { xs: 24, sm: 28 } }} />}
      </Fab>

      {/* Chat Window */}
      <Collapse in={isOpen} orientation="vertical">
        <Paper
          elevation={8}
          sx={{
            position: 'fixed',
            bottom: { xs: 80, sm: 100 },
            right: { xs: 16, sm: 24 },
            width: { xs: 'calc(100% - 32px)', sm: 400 },
            height: { xs: 'calc(100vh - 100px)', sm: 600 },
            maxHeight: { xs: 'calc(100vh - 100px)', sm: 600 },
            display: 'flex',
            flexDirection: 'column',
            zIndex: 999,
            borderRadius: 2
          }}
        >
          {/* Header */}
          <Box
            sx={{
              p: 2,
              backgroundColor: '#008080',
              color: 'white',
              borderRadius: '8px 8px 0 0',
              display: 'flex',
              alignItems: 'center',
              gap: 1
            }}
          >
            <SmartToy />
            <Typography variant="h6" sx={{ flexGrow: 1 }}>
              AI Shopping Assistant
            </Typography>
            <IconButton
              size="small"
              onClick={() => setIsOpen(false)}
              sx={{ color: 'white' }}
            >
              <Close />
            </IconButton>
          </Box>

          {/* Messages Area */}
          <Box
            sx={{
              flexGrow: 1,
              overflowY: 'auto',
              p: 2,
              backgroundColor: '#f5f5f5'
            }}
          >
            <List>
              {messages.map((message) => (
                <ListItem
                  key={message.id}
                  sx={{
                    flexDirection: message.type === 'user' ? 'row-reverse' : 'row',
                    alignItems: 'flex-start',
                    mb: 1
                  }}
                >
                  <ListItemAvatar
                    sx={{
                      minWidth: 40,
                      mr: message.type === 'user' ? 0 : 1,
                      ml: message.type === 'user' ? 1 : 0
                    }}
                  >
                    <Avatar
                      sx={{
                        bgcolor: message.type === 'user' ? '#008080' : '#ff9800',
                        width: 32,
                        height: 32
                      }}
                    >
                      {message.type === 'user' ? <Person /> : <SmartToy />}
                    </Avatar>
                  </ListItemAvatar>
                  <Box
                    sx={{
                      maxWidth: '70%',
                      backgroundColor: message.type === 'user' ? '#008080' : 'white',
                      color: message.type === 'user' ? 'white' : 'text.primary',
                      p: 1.5,
                      borderRadius: 2,
                      boxShadow: 1
                    }}
                  >
                    <Typography
                      variant="body2"
                      sx={{
                        whiteSpace: 'pre-wrap',
                        wordBreak: 'break-word'
                      }}
                    >
                      {message.content}
                    </Typography>

                    {/* Display search results as clickable items */}
                    {message.results && message.results.length > 0 && (
                      <Box sx={{ mt: 2 }}>
                        <Typography variant="caption" sx={{ fontWeight: 'bold', display: 'block', mb: 1 }}>
                          {message.results.length === message.totalResults 
                            ? `Showing all ${message.totalResults} results:`
                            : `Top ${message.results.length} of ${message.totalResults} results:`
                          }
                        </Typography>
                        {message.results.map((listing) => (
                          <Button
                            key={listing.id}
                            variant="outlined"
                            size="small"
                            onClick={() => handleListingClick(listing.id)}
                            sx={{
                              display: 'block',
                              width: '100%',
                              mb: 1,
                              textAlign: 'left',
                              justifyContent: 'flex-start',
                              color: '#008080',
                              borderColor: '#008080',
                              '&:hover': {
                                backgroundColor: 'rgba(0, 128, 128, 0.1)',
                                borderColor: '#006666'
                              }
                            }}
                          >
                            <Box>
                              <Typography variant="body2" sx={{ fontWeight: 'bold' }}>
                                {listing.title}
                              </Typography>
                              <Typography variant="caption" color="text.secondary">
                                ${listing.price?.toFixed(2) || '0.00'} • {listing.categoryName || 'Uncategorized'}
                              </Typography>
                            </Box>
                          </Button>
                        ))}
                      </Box>
                    )}
                  </Box>
                </ListItem>
              ))}
              {isTyping && (
                <ListItem>
                  <ListItemAvatar>
                    <Avatar sx={{ bgcolor: '#ff9800', width: 32, height: 32 }}>
                      <SmartToy />
                    </Avatar>
                  </ListItemAvatar>
                  <Box sx={{ p: 1.5, backgroundColor: 'white', borderRadius: 2 }}>
                    <CircularProgress size={16} />
                  </Box>
                </ListItem>
              )}
              <div ref={messagesEndRef} />
            </List>
          </Box>

          {/* Input Area */}
          <Box sx={{ p: 2, borderTop: '1px solid #e0e0e0' }}>
            <TextField
              inputRef={inputRef}
              fullWidth
              placeholder="Ask me anything... (e.g., 'Do you have a used textbook for CMPE 202?')"
              value={inputValue}
              onChange={(e) => setInputValue(e.target.value)}
              onKeyPress={handleKeyPress}
              disabled={isTyping}
              size="small"
              InputProps={{
                endAdornment: (
                  <InputAdornment position="end">
                    <IconButton
                      onClick={handleSend}
                      disabled={!inputValue.trim() || isTyping}
                      color="primary"
                      edge="end"
                    >
                      <Send />
                    </IconButton>
                  </InputAdornment>
                )
              }}
            />
          </Box>
        </Paper>
      </Collapse>
    </>
  );
};

export default AIChatBot;

