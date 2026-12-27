CREATE TABLE organization (
                              id UUID PRIMARY KEY,
                              name VARCHAR(255),
                              phone_number VARCHAR(50),
                              email_id VARCHAR(255),
                              address TEXT,
                              created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at TIMESTAMP WITH TIME ZONE
);