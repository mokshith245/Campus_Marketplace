-- V10__Fix_search_vector_for_jsonb_tags.sql
-- Update the search vector function to handle JSONB tags instead of array

-- Update the search vector function to handle JSONB tags (matching local database)
CREATE OR REPLACE FUNCTION update_products_search_vector()
RETURNS TRIGGER AS $$
BEGIN
    NEW.search_vector := 
        setweight(to_tsvector('english', COALESCE(NEW.title, '')), 'A') ||
        setweight(to_tsvector('english', COALESCE(NEW.description, '')), 'B') ||
        setweight(to_tsvector('english', COALESCE(NEW.tags::text, '')), 'C');
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Update existing rows to have correct search_vector
UPDATE products SET search_vector = 
    setweight(to_tsvector('english', COALESCE(title, '')), 'A') ||
    setweight(to_tsvector('english', COALESCE(description, '')), 'B') ||
    setweight(to_tsvector('english', COALESCE(tags::text, '')), 'C')
WHERE search_vector IS NOT NULL;
