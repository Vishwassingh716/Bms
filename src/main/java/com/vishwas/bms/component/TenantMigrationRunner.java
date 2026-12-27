package com.vishwas.bms.component;

import com.vishwas.bms.repository.TenantRepository;
import com.vishwas.bms.service.TenantMigrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TenantMigrationRunner implements ApplicationRunner {

    private final TenantRepository tenantRepository;
    private final TenantMigrationService migrationService;

    @Override
    public void run(ApplicationArguments args) {

        List<String> schemas = tenantRepository.findAllSchemas();

        for (String schema : schemas) {
            migrationService.migrate(schema);
        }
    }
}