//package com.vishwas.bms.service;
//
//import com.vishwas.bms.entity.Tenant;
//import com.vishwas.bms.repository.TenantRepository;
//import org.slf4j.LoggerFactory;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.stereotype.Service;
//
//import java.util.logging.Logger;
//import java.util.regex.Pattern;
//
//@Service
//public class TenantProvisioningService {
//
//    private static final Pattern SAFE_SCHEMA = Pattern.compile("^[a-z][a-z0-9_]{0,62}$");
//
//
//    private final TenantRepository tenantRepository;
//    private final TenantMigrationService migrationService;
//    private final JdbcTemplate jdbc;
//
//    public TenantProvisioningService(TenantRepository tenantRepository,
//                                     TenantMigrationService migrationService,
//                                     JdbcTemplate jdbc) {
//        this.tenantRepository = tenantRepository;
//        this.migrationService = migrationService;
//        this.jdbc = jdbc;
//    }
//
//    /** Creates tenant row (inactive), creates + migrates schema, then activates. */
//    public Tenant provision(String companyName, String schemaName) {
//        if (!SAFE_SCHEMA.matcher(schemaName).matches()) {
//            throw new IllegalArgumentException("Invalid schema name");
//        }
//
//        Tenant tenant = new Tenant();
//        tenant.setName(companyName);
//        tenant.setCompanyCode(schemaName);
////        tenant.setActive(false);
//        tenant = tenantRepository.save(tenant);       // committed immediately (own transaction)
//
//        try {
//            migrationService.migrate(schemaName);     // CREATE SCHEMA + run db/tenant/*.sql
////            tenant.setActive(true);
//            return tenantRepository.save(tenant);
//        } catch (Exception e) {
//
//            rollback(tenant);
//            throw new IllegalStateException("Could not create workspace", e);
//        }
//    }
//
//    public void rollback(Tenant tenant) {
//        try {
//            jdbc.execute("DROP SCHEMA IF EXISTS \"" + tenant.getCompanyCode() + "\" CASCADE");
//            tenantRepository.delete(tenant);
//        } catch (Exception ex) {
////            log.error("Rollback failed for {}. Manual cleanup needed", tenant.getSchemaName(), ex);
//        }
//    }
//}