import { useParams, useLocation, useNavigate } from 'react-router-dom';
import { Box, Container } from '@mui/material';
import Navbar from '../components/common/Navbar';
import ConversationChat from '../components/chat/ConversationChat';
import { useState, useEffect } from 'react';
import { CircularProgress, Alert } from '@mui/material';

const ChatPage = () => {
  const { conversationId } = useParams();
  const location = useLocation();
  const navigate = useNavigate();
  const [conversationData, setConversationData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const loadConversation = async () => {
      try {
        setLoading(true);
        setError(null);

        // Get conversation data from navigation state
        const stateData = location.state;

        if (stateData) {
          // Data passed from ConversationsPage or ListingDetailPage
          setConversationData({
            conversationId: stateData.conversationId || conversationId,
            otherUserId: stateData.otherUserId,
            otherUserName: stateData.otherUserName,
            listingId: stateData.listingId,
            listingTitle: stateData.listingTitle,
            listingImage: stateData.listingImage
          });
        } else {
          setError('Conversation data not found. Please navigate from the messages or listing page.');
        }
      } catch (err) {
        console.error('Error loading conversation:', err);
        setError(err.message || 'Failed to load conversation');
      } finally {
        setLoading(false);
      }
    };

    loadConversation();
  }, [conversationId, location.state]);

  const handleClose = () => {
    navigate('/messages');
  };

  if (loading) {
    return (
      <Box sx={{ minHeight: '100vh', backgroundColor: '#ffffff' }}>
        <Navbar />
        <Container sx={{ display: 'flex', justifyContent: 'center', alignItems: 'center', py: 8 }}>
          <CircularProgress sx={{ color: '#008080' }} />
        </Container>
      </Box>
    );
  }

  if (error || !conversationData) {
    return (
      <Box sx={{ minHeight: '100vh', backgroundColor: '#ffffff' }}>
        <Navbar />
        <Container sx={{ py: 4 }}>
          <Alert severity="error">
            {error || 'Conversation data not available'}
          </Alert>
        </Container>
      </Box>
    );
  }

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: '#ffffff', display: 'flex', flexDirection: 'column' }}>
      <Navbar />
      <Box sx={{ flexGrow: 1, display: 'flex', flexDirection: 'column', height: 'calc(100vh - 64px)' }}>
        <ConversationChat
          conversationId={conversationData.conversationId}
          otherUserId={conversationData.otherUserId}
          otherUserName={conversationData.otherUserName}
          listingId={conversationData.listingId}
          listingTitle={conversationData.listingTitle}
          listingImage={conversationData.listingImage}
          onClose={handleClose}
        />
      </Box>
    </Box>
  );
};

export default ChatPage;

