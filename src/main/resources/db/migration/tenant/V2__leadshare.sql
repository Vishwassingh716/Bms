CREATE TABLE lead_shares (
                             id UUID PRIMARY KEY,
                             lead_id UUID NOT NULL,
                             employee_id UUID NOT NULL,
                             shared_by UUID NOT NULL,
                             access_level VARCHAR(20) NOT NULL,
                             created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

                             CONSTRAINT fk_lead_shares_lead
                                 FOREIGN KEY (lead_id)
                                     REFERENCES leads(id) ON DELETE CASCADE,

                             CONSTRAINT fk_lead_shares_employee
                                 FOREIGN KEY (employee_id)
                                     REFERENCES employee(id) ON DELETE CASCADE,

                             CONSTRAINT fk_lead_shares_shared_by
                                 FOREIGN KEY (shared_by)
                                     REFERENCES employee(id),

                             CONSTRAINT uq_lead_shares_lead_employee
                                 UNIQUE (lead_id, employee_id),

                             CHECK (access_level IN ('VIEW', 'EDIT'))
);

CREATE TABLE IF NOT EXISTS lead_access_grants (
                                                  id UUID PRIMARY KEY,
                                                  owner_id UUID NOT NULL,
                                                  employee_id UUID NOT NULL,
                                                  access_level VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,

                             CONSTRAINT uk_lead_access_grant_owner_employee
                             UNIQUE (owner_id, employee_id),

    CONSTRAINT chk_lead_access_grant_level
    CHECK (access_level IN ('VIEW', 'EDIT'))
    );

CREATE INDEX idx_lead_access_grants_owner
    ON lead_access_grants (owner_id);

CREATE INDEX idx_lead_access_grants_employee
    ON lead_access_grants (employee_id);