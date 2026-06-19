-- Create organizations table
CREATE TABLE IF NOT EXISTS organizations (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    phone VARCHAR(50),
    logo VARCHAR(255),
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(50),
    password VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL, -- ACTIVE, INACTIVE, LOCKED, PENDING
    organization_id UUID REFERENCES organizations(id) ON DELETE SET NULL,
    profile_image VARCHAR(255),
    email_verified BOOLEAN DEFAULT FALSE NOT NULL,
    last_login TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    deleted BOOLEAN DEFAULT FALSE NOT NULL
);

-- Create roles table
CREATE TABLE IF NOT EXISTS roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    description VARCHAR(255),
    active BOOLEAN DEFAULT TRUE NOT NULL
);

-- Create user_roles join table
CREATE TABLE IF NOT EXISTS user_roles (
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- Create subscriptions table
CREATE TABLE IF NOT EXISTS subscriptions (
    id BIGSERIAL PRIMARY KEY,
    plan VARCHAR(100) UNIQUE NOT NULL, -- FREE, PRO, AGENT, ENTERPRISE
    description VARCHAR(255),
    monthly_price NUMERIC(10, 2) NOT NULL,
    annual_price NUMERIC(10, 2) NOT NULL,
    active BOOLEAN DEFAULT TRUE NOT NULL
);

-- Create user_subscriptions table
CREATE TABLE IF NOT EXISTS user_subscriptions (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(id) ON DELETE CASCADE NOT NULL,
    subscription_id BIGINT REFERENCES subscriptions(id) ON DELETE CASCADE NOT NULL,
    status VARCHAR(50) NOT NULL, -- ACTIVE, EXPIRED, CANCELLED
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    auto_renew BOOLEAN DEFAULT TRUE NOT NULL
);

-- Create refresh_tokens table
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(id) ON DELETE CASCADE NOT NULL,
    token TEXT UNIQUE NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    revoked BOOLEAN DEFAULT FALSE NOT NULL
);

-- Create agent_verifications table
CREATE TABLE IF NOT EXISTS agent_verifications (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(id) ON DELETE CASCADE NOT NULL,
    rera_number VARCHAR(100) NOT NULL,
    license_document VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL, -- PENDING, APPROVED, REJECTED
    submitted_at TIMESTAMP NOT NULL,
    verified_at TIMESTAMP,
    verified_by VARCHAR(255)
);

-- Index creation for faster queries
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_token ON refresh_tokens(token);
CREATE INDEX IF NOT EXISTS idx_agent_verifications_user_id ON agent_verifications(user_id);
CREATE INDEX IF NOT EXISTS idx_user_subscriptions_user_id ON user_subscriptions(user_id);

-- Seed Roles
INSERT INTO roles (name, description, active) VALUES
('TENANT', 'Default tenant/regular user role', true),
('INVESTOR', 'Investor role with yield and roi statistics access', true),
('AGENT', 'Verified RERA agent role with client management dashboard', true),
('ADMIN', 'Internal STRATA administrator role', true),
('AGENCY', 'Organization level Agency role for multiple agents', true),
('DEVELOPER', 'Developer role for tracking real estate projects', true),
('BANK', 'Mortgage and financial partner role', true),
('RESEARCHER', 'Researcher and data analysis specialist role', true),
('SUPER_ADMIN', 'Strata owner with super permissions', true)
ON CONFLICT (name) DO UPDATE SET description = EXCLUDED.description;

-- Seed Subscriptions
INSERT INTO subscriptions (plan, description, monthly_price, annual_price, active) VALUES
('FREE', 'Basic search and general real estate queries', 0.00, 0.00, true),
('PRO', 'Advanced search, yield/ROI tracking and analytics tools', 49.00, 490.00, true),
('AGENT', 'Full agent platform tools, client report builder and listings tracker', 99.00, 990.00, true),
('ENTERPRISE', 'Full platform features, white-labeled client tools and dedicated API limits', 299.00, 2990.00, true)
ON CONFLICT (plan) DO UPDATE SET description = EXCLUDED.description, monthly_price = EXCLUDED.monthly_price, annual_price = EXCLUDED.annual_price;
