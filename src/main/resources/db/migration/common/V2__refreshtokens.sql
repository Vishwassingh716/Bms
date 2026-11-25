CREATE TABLE public.refresh_tokens (
                                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                       user_id UUID NOT NULL,

                                       token_hash VARCHAR(64) NOT NULL UNIQUE,

                                       expires_at TIMESTAMPTZ NOT NULL,

                                       revoked_at TIMESTAMPTZ,

                                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                       CONSTRAINT fk_refresh_tokens_user
                                           FOREIGN KEY (user_id)
                                               REFERENCES public.bms_user(id)
                                               ON DELETE CASCADE
);

CREATE INDEX idx_refresh_tokens_user_id
    ON public.refresh_tokens(user_id);