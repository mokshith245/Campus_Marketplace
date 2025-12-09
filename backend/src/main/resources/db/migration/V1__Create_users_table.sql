-- Create users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone VARCHAR(15),
    graduation_year INTEGER,
    major VARCHAR(100),
    profile_picture_url TEXT,
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
    account_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    email_verification_token VARCHAR(255),
    verification_token_expiry TIMESTAMP,
    reset_password_token VARCHAR(255),
    reset_password_expires TIMESTAMP,
    last_login TIMESTAMP,
    login_count INTEGER DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP
    -- Note: FK to tenants table removed as tenants table is in master DB, not tenant DB
);

-- Create indexes for better query performance
CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_user_status ON users(account_status);
CREATE INDEX idx_user_verification_token ON users(email_verification_token) WHERE email_verification_token IS NOT NULL;
CREATE INDEX idx_user_reset_token ON users(reset_password_token) WHERE reset_password_token IS NOT NULL;
CREATE INDEX idx_user_deleted ON users(deleted_at) WHERE deleted_at IS NULL;

-- Add check constraints
ALTER TABLE users ADD CONSTRAINT chk_user_role 
    CHECK (role IN ('STUDENT', 'ADMIN', 'SUPER_ADMIN'));

ALTER TABLE users ADD CONSTRAINT chk_user_status 
    CHECK (account_status IN ('PENDING', 'ACTIVE', 'SUSPENDED'));

-- Add comments
COMMENT ON TABLE users IS 'Stores user account information';
COMMENT ON COLUMN users.email IS 'User email address (university email)';
COMMENT ON COLUMN users.role IS 'User role: STUDENT, ADMIN, or SUPER_ADMIN';
COMMENT ON COLUMN users.account_status IS 'User status: PENDING, ACTIVE, or SUSPENDED';
COMMENT ON COLUMN users.email_verified IS 'Whether the user has verified their email';
COMMENT ON COLUMN users.deleted_at IS 'Soft delete timestamp';
