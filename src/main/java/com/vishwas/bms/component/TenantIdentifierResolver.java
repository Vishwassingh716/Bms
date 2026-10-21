package com.vishwas.bms.component;

import com.vishwas.bms.context.TenantContext;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;


@Component
public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver<String> {

    public static final String DEFAULT_SCHEMA = "public";

    @Override
    public String resolveCurrentTenantIdentifier() {
        String tenant = TenantContext.getTenant();
        return tenant != null ? tenant : DEFAULT_SCHEMA;   // login, signup, etc. use public
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}
