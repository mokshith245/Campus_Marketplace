-- Create chat_conversations table
CREATE TABLE IF NOT EXISTS chat_conversations (
    id BIGSERIAL PRIMARY KEY,
    listing_id BIGINT NOT NULL,
    buyer_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    last_message TEXT,
    last_message_sender_id BIGINT,
    unread_count_buyer INTEGER DEFAULT 0,
    unread_count_seller INTEGER DEFAULT 0,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_conversation_listing FOREIGN KEY (listing_id) 
        REFERENCES products(id) ON DELETE CASCADE,
    CONSTRAINT fk_conversation_buyer FOREIGN KEY (buyer_id) 
        REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_conversation_seller FOREIGN KEY (seller_id) 
        REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_conversation_last_sender FOREIGN KEY (last_message_sender_id) 
        REFERENCES users(id) ON DELETE SET NULL,
    
    -- One conversation per listing-buyer pair
    CONSTRAINT uk_listing_buyer UNIQUE (listing_id, buyer_id)
);

-- Create chat_messages table
CREATE TABLE IF NOT EXISTS chat_messages (
    id BIGSERIAL PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    message TEXT NOT NULL,
    message_type VARCHAR(20) DEFAULT 'TEXT',
    is_read BOOLEAN DEFAULT FALSE,
    read_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_message_conversation FOREIGN KEY (conversation_id) 
        REFERENCES chat_conversations(id) ON DELETE CASCADE,
    CONSTRAINT fk_message_sender FOREIGN KEY (sender_id) 
        REFERENCES users(id) ON DELETE CASCADE
);

-- Indexes for chat_conversations
CREATE INDEX IF NOT EXISTS idx_conversations_buyer ON chat_conversations(buyer_id);
CREATE INDEX IF NOT EXISTS idx_conversations_seller ON chat_conversations(seller_id);
CREATE INDEX IF NOT EXISTS idx_conversations_listing ON chat_conversations(listing_id);
CREATE INDEX IF NOT EXISTS idx_conversations_status ON chat_conversations(status);
CREATE INDEX IF NOT EXISTS idx_conversations_updated ON chat_conversations(updated_at DESC);

-- Indexes for chat_messages
CREATE INDEX IF NOT EXISTS idx_messages_conversation ON chat_messages(conversation_id);
CREATE INDEX IF NOT EXISTS idx_messages_sender ON chat_messages(sender_id);
CREATE INDEX IF NOT EXISTS idx_messages_created ON chat_messages(created_at ASC);
CREATE INDEX IF NOT EXISTS idx_messages_unread ON chat_messages(conversation_id, is_read) 
    WHERE is_read = FALSE;

-- Trigger to update conversation's updated_at on new message
CREATE OR REPLACE FUNCTION update_conversation_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    UPDATE chat_conversations 
    SET updated_at = CURRENT_TIMESTAMP 
    WHERE id = NEW.conversation_id;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_update_conversation_timestamp
AFTER INSERT ON chat_messages
FOR EACH ROW
EXECUTE FUNCTION update_conversation_timestamp();
