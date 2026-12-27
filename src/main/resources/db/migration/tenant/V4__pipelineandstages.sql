-- ============================================
-- PIPELINE TABLE
-- ============================================

CREATE TABLE pipeline (

                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                          name VARCHAR(255) NOT NULL,

                          owner_id UUID NOT NULL,
                          owner_name VARCHAR(255),
                          owner_role VARCHAR(100),

                          organization_id UUID,
                          organization_name VARCHAR(255),

                          created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP WITH TIME ZONE

);


-- ============================================
-- STAGES TABLE
-- ============================================

CREATE TABLE stages (

                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                        name VARCHAR(255) NOT NULL,

                        pipeline_id UUID NOT NULL,

                        "position" INTEGER NOT NULL,

                        created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP WITH TIME ZONE,

                        CONSTRAINT fk_stages_pipeline
                            FOREIGN KEY (pipeline_id)
                                REFERENCES pipeline(id)
                                ON DELETE CASCADE,

                        CONSTRAINT uk_pipeline_stage_position
                            UNIQUE (pipeline_id, "position")

);


-- ============================================
-- INDEXES
-- ============================================

CREATE INDEX idx_pipeline_owner
    ON pipeline(owner_id);

CREATE INDEX idx_pipeline_organization
    ON pipeline(organization_id);

CREATE INDEX idx_stages_pipeline
    ON stages(pipeline_id);