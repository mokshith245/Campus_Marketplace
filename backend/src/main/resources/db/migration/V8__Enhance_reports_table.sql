-- V6__Enhance_reports_table.sql
-- Enhance reports table for complete reporting functionality

-- Add admin_action column if it doesn't exist
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'reports' AND column_name = 'admin_action'
    ) THEN
        ALTER TABLE reports ADD COLUMN admin_action VARCHAR(50);
    END IF;
END $$;

-- Add updated_at column if it doesn't exist
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'reports' AND column_name = 'updated_at'
    ) THEN
        ALTER TABLE reports ADD COLUMN updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;
    END IF;
END $$;

-- Rename resolved_by to admin_id for consistency (if it exists and hasn't been renamed)
DO $$ 
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'reports' AND column_name = 'resolved_by'
    ) AND NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'reports' AND column_name = 'admin_id'
    ) THEN
        ALTER TABLE reports RENAME COLUMN resolved_by TO admin_id;
    END IF;
END $$;

-- Add admin_id column if it doesn't exist (in case resolved_by was already renamed or doesn't exist)
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'reports' AND column_name = 'admin_id'
    ) THEN
        ALTER TABLE reports ADD COLUMN admin_id BIGINT REFERENCES users(id);
    END IF;
END $$;

-- Update status values to match our enum (PENDING, RESOLVED, REJECTED)
-- Note: This doesn't change existing data, just ensures the column can handle these values

-- Add unique constraint on (product_id, reporter_id) to prevent duplicate reports
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint 
        WHERE conname = 'reports_listing_reporter_unique'
    ) THEN
        ALTER TABLE reports ADD CONSTRAINT reports_listing_reporter_unique 
            UNIQUE (product_id, reporter_id);
    END IF;
END $$;

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_reports_product_id ON reports(product_id);
CREATE INDEX IF NOT EXISTS idx_reports_reporter_id ON reports(reporter_id);
CREATE INDEX IF NOT EXISTS idx_reports_status ON reports(status);
CREATE INDEX IF NOT EXISTS idx_reports_admin_id ON reports(admin_id);
CREATE INDEX IF NOT EXISTS idx_reports_created_at ON reports(created_at);
CREATE INDEX IF NOT EXISTS idx_reports_pending ON reports(status) WHERE status = 'PENDING';

-- Create trigger to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_reports_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS update_reports_updated_at_trigger ON reports;
CREATE TRIGGER update_reports_updated_at_trigger
    BEFORE UPDATE ON reports
    FOR EACH ROW
    EXECUTE FUNCTION update_reports_updated_at();

-- Add comments for documentation
COMMENT ON TABLE reports IS 'Stores reports submitted by users about listings';
COMMENT ON COLUMN reports.reason IS 'Reason for report: INAPPROPRIATE_CONTENT, FAKE_LISTING, SPAM, FRAUD, HARASSMENT, PROHIBITED_ITEM, OTHER';
COMMENT ON COLUMN reports.status IS 'Report status: PENDING, RESOLVED, REJECTED';
COMMENT ON COLUMN reports.admin_action IS 'Action taken by admin: REMOVE_LISTING, WARN_USER, SUSPEND_USER, BAN_USER, NO_ACTION';

