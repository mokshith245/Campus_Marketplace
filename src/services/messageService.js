import api from './api';

/**
 * Get all conversations for the current user
 */
export const getConversations = async (page = 0, size = 20) => {
  try {
    const response = await api.get('/chat/conversations', {
      params: { page, size }
    });
    return response.data;
  } catch (error) {
    console.error('Error fetching conversations:', error);
    throw error;
  }
};

/**
 * Get messages in a conversation
 */
export const getConversationMessages = async (conversationId, page = 0, size = 50) => {
  try {
    const response = await api.get(`/chat/conversations/${conversationId}/messages`, {
      params: { page, size }
    });
    return response.data;
  } catch (error) {
    console.error('Error fetching messages:', error);
    throw error;
  }
};

/**
 * Send a message
 */
export const sendMessage = async (listingId, message, messageType = 'TEXT') => {
  try {
    const response = await api.post('/chat/messages', {
      listingId,
      message,
      messageType
    });
    return response.data;
  } catch (error) {
    console.error('Error sending message:', error);
    throw error;
  }
};

/**
 * Mark messages as read
 */
export const markMessagesAsRead = async (conversationId) => {
  try {
    await api.put(`/chat/conversations/${conversationId}/read`);
    return { success: true };
  } catch (error) {
    console.error('Error marking messages as read:', error);
    throw error;
  }
};

/**
 * Archive a conversation
 */
export const archiveConversation = async (conversationId) => {
  try {
    await api.put(`/chat/conversations/${conversationId}/archive`);
    return { success: true };
  } catch (error) {
    console.error('Error archiving conversation:', error);
    throw error;
  }
};

/**
 * Get unread conversations count
 */
export const getUnreadCount = async () => {
  try {
    const response = await api.get('/chat/conversations/unread-count');
    return response.data.unreadCount;
  } catch (error) {
    console.error('Error getting unread count:', error);
    throw error;
  }
};

