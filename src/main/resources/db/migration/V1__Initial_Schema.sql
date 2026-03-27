-- V1__Initial_Schema.sql
-- Initial database schema for Sub-Tracker API

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ==========================================
-- Users Table
-- ==========================================
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    account_non_expired BOOLEAN NOT NULL DEFAULT TRUE,
    account_non_locked BOOLEAN NOT NULL DEFAULT TRUE,
    credentials_non_expired BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_tenant_id ON users(tenant_id);

-- ==========================================
-- User Roles Table
-- ==========================================
CREATE TABLE user_roles (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, role)
);

CREATE INDEX idx_user_roles_user_id ON user_roles(user_id);

-- ==========================================
-- Categories Table
-- ==========================================
CREATE TABLE categories (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    color VARCHAR(7) DEFAULT '#6366F1',
    icon VARCHAR(50),
    description VARCHAR(500),
    display_order INTEGER DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT unique_category_name_per_user UNIQUE (user_id, name)
);

CREATE INDEX idx_categories_user_id ON categories(user_id);
CREATE INDEX idx_categories_tenant_id ON categories(tenant_id);

-- ==========================================
-- Subscriptions Table
-- ==========================================
CREATE TABLE subscriptions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_id UUID REFERENCES categories(id) ON DELETE SET NULL,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    provider VARCHAR(255),
    amount DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    billing_cycle VARCHAR(20) NOT NULL,
    custom_billing_days INTEGER,
    start_date DATE NOT NULL,
    next_billing_date DATE,
    end_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    auto_renew BOOLEAN NOT NULL DEFAULT TRUE,
    website_url VARCHAR(500),
    logo_url VARCHAR(500),
    notes VARCHAR(2000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_billing_cycle CHECK (billing_cycle IN ('WEEKLY', 'MONTHLY', 'QUARTERLY', 'YEARLY', 'CUSTOM')),
    CONSTRAINT chk_status CHECK (status IN ('ACTIVE', 'PAUSED', 'CANCELLED', 'EXPIRED'))
);

CREATE INDEX idx_subscriptions_user_id ON subscriptions(user_id);
CREATE INDEX idx_subscriptions_tenant_id ON subscriptions(tenant_id);
CREATE INDEX idx_subscriptions_status ON subscriptions(status);
CREATE INDEX idx_subscriptions_next_billing ON subscriptions(next_billing_date);
CREATE INDEX idx_subscriptions_category_id ON subscriptions(category_id);

-- ==========================================
-- Reminders Table
-- ==========================================
CREATE TABLE reminders (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    subscription_id UUID NOT NULL REFERENCES subscriptions(id) ON DELETE CASCADE,
    remind_days_before INTEGER NOT NULL DEFAULT 3,
    remind_date DATE,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    sent BOOLEAN NOT NULL DEFAULT FALSE,
    sent_at TIMESTAMP,
    message VARCHAR(500),
    notification_type VARCHAR(20) DEFAULT 'EMAIL',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_notification_type CHECK (notification_type IN ('EMAIL', 'PUSH', 'SMS')),
    CONSTRAINT unique_reminder_per_subscription UNIQUE (subscription_id, user_id)
);

CREATE INDEX idx_reminders_user_id ON reminders(user_id);
CREATE INDEX idx_reminders_subscription_id ON reminders(subscription_id);
CREATE INDEX idx_reminders_tenant_id ON reminders(tenant_id);
CREATE INDEX idx_reminders_remind_date ON reminders(remind_date);
CREATE INDEX idx_reminders_due ON reminders(remind_date, enabled, sent);

-- ==========================================
-- Comments/Documentation
-- ==========================================

-- Multi-tenancy Notes:
-- 
-- Current Implementation: Shared Database with Tenant Discriminator
-- - All tables include a tenant_id column for future multi-tenant support
-- - Currently, this column can be NULL for single-tenant deployments
-- - Application-level filtering by tenant_id should be enforced in queries
-- 
-- Evolution Path:
-- 1. To enforce tenant isolation at the database level:
--    - Add NOT NULL constraint to tenant_id columns
--    - Create row-level security policies (PostgreSQL RLS)
-- 
-- 2. For separate schema per tenant:
--    - Remove tenant_id columns (or keep for cross-tenant queries)
--    - Implement schema routing in Spring Boot
-- 
-- 3. For separate database per tenant:
--    - Configure multiple datasources
--    - Implement AbstractRoutingDataSource
