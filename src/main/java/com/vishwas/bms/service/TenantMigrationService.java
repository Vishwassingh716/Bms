package com.vishwas.bms.service;


import org.flywaydb.core.Flyway;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;

@Service
public class TenantMigrationService {

    private final DataSource dataSource;

    public TenantMigrationService(DataSource dataSource){
        this.dataSource = dataSource;
    }

    public void migrate(String schema){
        Flyway.configure()
                .dataSource(dataSource)
                .schemas(schema)              // history table lives inside each tenant schema
                .defaultSchema(schema)
                .createSchemas(true)
                .locations("classpath:db/migration/tenant")
                .load()
                .migrate();
    }
}
