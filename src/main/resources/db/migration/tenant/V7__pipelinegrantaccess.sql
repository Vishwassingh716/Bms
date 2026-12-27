
CREATE TABLE pipeline_access_grants (
                                        id UUID PRIMARY KEY,

                                        owner_id UUID NOT NULL,

                                        employee_id UUID NOT NULL,

                                        created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                        CONSTRAINT uk_pipeline_access_grant_owner_employee
                                            UNIQUE (owner_id, employee_id)
);

-- Index to efficiently find grants belonging to an owner
CREATE INDEX idx_pipeline_access_grants_owner_id
    ON pipeline_access_grants(owner_id);

-- Index to efficiently find grants given to an employee
CREATE INDEX idx_pipeline_access_grants_employee_id
    ON pipeline_access_grants(employee_id);
