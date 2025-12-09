-- V9__Change_tags_to_jsonb.sql
-- Change tags column from VARCHAR[] to JSONB

-- Convert existing array data to JSONB format
ALTER TABLE products 
ALTER COLUMN tags TYPE JSONB 
USING CASE 
    WHEN tags IS NULL THEN '[]'::jsonb
    ELSE to_jsonb(tags)
END;

-- Set default value
ALTER TABLE products 
ALTER COLUMN tags SET DEFAULT '[]'::jsonb;
