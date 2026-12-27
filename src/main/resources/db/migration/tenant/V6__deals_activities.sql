
-- =====================================================
-- 1. DEALS TABLE
-- =====================================================

CREATE TABLE deals (
                       id UUID PRIMARY KEY,
                       name VARCHAR(255),

                       budget BIGINT,
                       deal_value BIGINT,

                       expected_closing_date DATE,
                       deal_status_type VARCHAR(255),

                       lead_id UUID,
                       pipeline_id UUID NOT NULL,
                       stage_id UUID NOT NULL,
                       organization_id UUID,

                       created_by UUID,
                       owner_id UUID,

                       phone_number VARCHAR(255),
                       instagram_id VARCHAR(255),
                       email_id VARCHAR(255),
                       linkedin_id VARCHAR(255),
                       twitter_id VARCHAR(255),

                       address VARCHAR(255),
                       notes VARCHAR(255),

                       rating INTEGER,

                       custom_fields JSONB NOT NULL DEFAULT '{}'::jsonb,
                       deliverable_fields JSONB NOT NULL DEFAULT '{}'::jsonb,

                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMPTZ,

                       CONSTRAINT chk_deal_rating
                           CHECK (rating IS NULL OR rating BETWEEN 0 AND 5)
);


-- =====================================================
-- 2. ACTIVITY TYPES TABLE
-- =====================================================

CREATE TABLE activity_types (
                                id UUID PRIMARY KEY,
                                name VARCHAR(255) NOT NULL,

                                icon VARCHAR(50),
                                color VARCHAR(30),

                                active BOOLEAN NOT NULL DEFAULT TRUE,

                                created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                updated_at TIMESTAMPTZ
);

-- Case-insensitive unique activity type names
CREATE UNIQUE INDEX uk_activity_type_name
    ON activity_types (LOWER(name));


-- =====================================================
-- 3. ACTIVITIES TABLE
-- =====================================================

CREATE TABLE activities (
                            id UUID PRIMARY KEY,
                            name VARCHAR(255),

                            created_by UUID,
                            assigned_to UUID,

                            deal_id UUID,
                            lead_id UUID,
                            pipeline_id UUID,

                            assigned_at TIMESTAMP WITHOUT TIME ZONE,

                            activity_type_name VARCHAR(255),

                            link VARCHAR(255),
                            notes VARCHAR(255),

                            completed_at TIMESTAMP WITHOUT TIME ZONE,

                            activity_status VARCHAR(255),

                            created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMPTZ,

                            CONSTRAINT chk_activity_parent
                                CHECK (
                                    (deal_id IS NOT NULL AND lead_id IS NULL)
                                        OR
                                    (deal_id IS NULL AND lead_id IS NOT NULL)
                                    )
);


-- =====================================================
-- 4. DEAL INDEXES
-- =====================================================

CREATE INDEX idx_deals_pipeline
    ON deals(pipeline_id);

CREATE INDEX idx_deals_stage
    ON deals(stage_id);

CREATE INDEX idx_deals_lead
    ON deals(lead_id);

CREATE INDEX idx_deals_owner
    ON deals(owner_id);

CREATE INDEX idx_deals_created_by
    ON deals(created_by);

CREATE INDEX idx_deals_organization
    ON deals(organization_id);

CREATE INDEX idx_deals_pipeline_stage
    ON deals(pipeline_id, stage_id);

CREATE INDEX idx_deals_pipeline_owner
    ON deals(pipeline_id, owner_id);


-- =====================================================
-- 5. ACTIVITY INDEXES
-- =====================================================

CREATE INDEX idx_activity_pipeline
    ON activities(pipeline_id);

CREATE INDEX idx_activity_deal
    ON activities(deal_id);

CREATE INDEX idx_activity_lead
    ON activities(lead_id);

CREATE INDEX idx_activity_assigned_to
    ON activities(assigned_to);

CREATE INDEX idx_activity_pipeline_deal
    ON activities(pipeline_id, deal_id);

CREATE INDEX idx_activity_pipeline_status
    ON activities(pipeline_id, activity_status);

CREATE INDEX idx_activity_type_name
    ON activities(activity_type_name);
