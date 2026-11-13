CREATE TABLE IF NOT EXISTS leads (
                                     id UUID PRIMARY KEY,
                                     name VARCHAR(255),
    phone_number VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE
                             );

CREATE INDEX idx_leads_phone_number
    ON leads (phone_number);


CREATE TABLE employee (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                          user_id UUID NOT NULL UNIQUE,

                          name VARCHAR(255),

                          email_id VARCHAR(255) NOT NULL UNIQUE,

                          designation VARCHAR(255),

                          joining_date DATE
);

CREATE INDEX idx_employee_user_id
    ON employee(user_id);