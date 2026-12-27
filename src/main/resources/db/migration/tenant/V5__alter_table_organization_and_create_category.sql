-- Create category table
CREATE TABLE category (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Add categoryName to organization
ALTER TABLE organization
    ADD COLUMN category_name VARCHAR(255);

-- Index for filtering organizations by category
CREATE INDEX idx_organization_category_name
    ON organization(category_name);