import api from './api';

/**
 * Chat service for AI-powered search (NOT for user-to-user messaging)
 * This service provides natural language search capabilities using OpenAI
 * For user messaging, see messageService.js
 */

/**
 * Parse user query using AI and get search results from backend
 * @param {string} query - User's natural language query
 * @param {Array} listings - Not used anymore, kept for backward compatibility
 * @returns {Promise<Object>} - Parsed search parameters, AI response, and results
 */
export const parseSearchQuery = async (query, listings = []) => {
  try {
    // Call the smart search endpoint which uses OpenAI
    const response = await api.post('/search/smart', { query });
    
    const results = response.data.content || [];
    
    // Generate a friendly AI response based on results
    let aiResponse = "";
    if (results.length === 0) {
      aiResponse = "I couldn't find any listings matching your search. Try rephrasing your question or browse all listings.";
    } else if (results.length === 1) {
      aiResponse = `I found 1 listing that matches your search!`;
    } else {
      aiResponse = `I found ${results.length} listings that match your search. Here are the top results:`;
    }

    return {
      aiResponse,
      originalQuery: query,
      results,
      totalResults: response.data.totalElements || results.length
    };
  } catch (error) {
    console.error('Error calling smart search API:', error);
    
    // Fallback to simple error message
    return {
      aiResponse: "Sorry, I encountered an error processing your request. Please try browsing the listings manually.",
      originalQuery: query,
      results: [],
      totalResults: 0,
      error: true
    };
  }
};

