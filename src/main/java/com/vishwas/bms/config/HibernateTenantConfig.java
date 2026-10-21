package com.vishwas.bms.config;


import com.vishwas.bms.component.SchemaConnectionProvider;
import com.vishwas.bms.component.TenantIdentifierResolver;
import org.hibernate.cfg.AvailableSettings;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HibernateTenantConfig {

    @Bean
    HibernatePropertiesCustomizer tenantCustomizer(SchemaConnectionProvider provider,
                                                   TenantIdentifierResolver resolver) {
        return props -> {
            props.put(AvailableSettings.MULTI_TENANT_CONNECTION_PROVIDER, provider);
            props.put(AvailableSettings.MULTI_TENANT_IDENTIFIER_RESOLVER, resolver);
        };
    }
}
