CREATE TABLE IF NOT EXISTS leads (
                                     id UUID PRIMARY KEY,
                                     name VARCHAR(255),
    phone_number VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE
                             );

CREATE INDEX idx_leads_phone_number
    ON leads (phone_number);