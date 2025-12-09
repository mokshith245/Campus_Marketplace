-- V5__Enhance_products_for_listings.sql
-- Enhance products table for listing management and search functionality

-- Add course_id column if it doesn't exist (for textbook listings)
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'products' AND column_name = 'course_id'
    ) THEN
        ALTER TABLE products ADD COLUMN course_id BIGINT REFERENCES courses(id);
    END IF;
END $$;

-- Add search_vector column for full-text search
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'products' AND column_name = 'search_vector'
    ) THEN
        ALTER TABLE products ADD COLUMN search_vector tsvector;
    END IF;
END $$;

-- Create index for course_id
CREATE INDEX IF NOT EXISTS idx_products_course_id ON products(course_id);

-- Create GIN index for full-text search
CREATE INDEX IF NOT EXISTS idx_products_search_vector ON products USING GIN(search_vector);

-- Create index for status and created_at (common query pattern)
CREATE INDEX IF NOT EXISTS idx_products_status_created ON products(status, created_at DESC);

-- Create index for price range queries
CREATE INDEX IF NOT EXISTS idx_products_price ON products(price);

-- Create function to update search_vector
CREATE OR REPLACE FUNCTION update_products_search_vector()
RETURNS TRIGGER AS $$
BEGIN
    NEW.search_vector := 
        setweight(to_tsvector('english', COALESCE(NEW.title, '')), 'A') ||
        setweight(to_tsvector('english', COALESCE(NEW.description, '')), 'B') ||
        setweight(to_tsvector('english', COALESCE(array_to_string(NEW.tags, ' '), '')), 'C');
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create trigger to auto-update search_vector
DROP TRIGGER IF EXISTS products_search_vector_update ON products;
CREATE TRIGGER products_search_vector_update
    BEFORE INSERT OR UPDATE ON products
    FOR EACH ROW
    EXECUTE FUNCTION update_products_search_vector();

-- Update existing rows to have search_vector
UPDATE products SET search_vector = 
    setweight(to_tsvector('english', COALESCE(title, '')), 'A') ||
    setweight(to_tsvector('english', COALESCE(description, '')), 'B') ||
    setweight(to_tsvector('english', COALESCE(array_to_string(tags, ' '), '')), 'C')
WHERE search_vector IS NULL;

