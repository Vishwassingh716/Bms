CREATE TABLE leads (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                       name VARCHAR(255),

                       created_by UUID NOT NULL,
                       owner_id UUID NOT NULL,

                       phone_number VARCHAR(255),
                       instagram_id VARCHAR(255),
                       email_id VARCHAR(255),
                       linkedin_id VARCHAR(255),
                       twitter_id VARCHAR(255),

                       address TEXT,
                       notes TEXT,

                       visibility VARCHAR(20) NOT NULL DEFAULT 'PUBLIC',

                       rating INTEGER CHECK (rating >= 0 AND rating <= 5),

                       custom_fields JSONB DEFAULT '{}'::jsonb,

                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_leads_phone_number
    ON leads (phone_number);

CREATE INDEX idx_leads_owner_id ON leads(owner_id);

CREATE INDEX idx_leads_visibility ON leads(visibility);

CREATE INDEX idx_leads_created_by ON leads(created_by);


CREATE TABLE employee (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                          user_id UUID NOT NULL UNIQUE,

                          name VARCHAR(255),

                          email_id VARCHAR(255) NOT NULL UNIQUE,

                          status VARCHAR(30) NOT NULL,

                          designation VARCHAR(255),

                          joining_date DATE
);

CREATE INDEX idx_employee_user_id
    ON employee(user_id);


CREATE TABLE contact (
                         id UUID PRIMARY KEY,
                         created_by UUID,

                         first_name VARCHAR(255),
                         last_name VARCHAR(255),

                         company_name VARCHAR(255),
                         designation VARCHAR(255),

                         email_id VARCHAR(255) NOT NULL,
                         phone_number VARCHAR(255),

                         instagram_id VARCHAR(255),
                         linkedin_id VARCHAR(255),
                         twitter_id VARCHAR(255),

                         address VARCHAR(255),

                         type VARCHAR(255) NOT NULL,

                         notes VARCHAR(255),

                         created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL
);

CREATE INDEX idx_contact_type ON contact(type);

CREATE INDEX idx_contact_first_last_name
    ON contact (first_name, last_name);