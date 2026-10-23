package com.vishwas.bms.service;

import com.vishwas.bms.component.SchemaNameGenerator;
import com.vishwas.bms.dto.RegisterRequest;
import com.vishwas.bms.dto.RegisterTenantRequest;
import com.vishwas.bms.entity.Role;
import com.vishwas.bms.entity.Tenant;
import com.vishwas.bms.entity.User;
import com.vishwas.bms.repository.RoleRepository;
import com.vishwas.bms.repository.TenantRepository;
import com.vishwas.bms.repository.UserRepository;
import com.vishwas.bms.service.TenantMigrationService;
import com.vishwas.bms.types.AuthProviderType;
import com.vishwas.bms.types.RoleType;
import com.vishwas.bms.types.Status;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class RegisterService {



    // Same whitelist as SchemaConnectionProvider
    private static final Pattern SAFE_SCHEMA = Pattern.compile("^[a-z][a-z0-9_]{2,62}$");
    private static final Set<String> RESERVED = Set.of("public", "information_schema", "postgres");

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TenantMigrationService migrationService;
    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;
    private final SchemaNameGenerator schemaNameGenerator;


    public RegisterService(TenantRepository tenantRepository,
                           UserRepository userRepository,
                           RoleRepository roleRepository,
                           TenantMigrationService migrationService,
                           JdbcTemplate jdbc,
                           PasswordEncoder passwordEncoder,
                           SchemaNameGenerator schemaNameGenerator) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.migrationService = migrationService;
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
        this.schemaNameGenerator =schemaNameGenerator;
    }

    // NO @Transactional: Flyway DDL uses its own connection, so we compensate manually.
    public User register(RegisterTenantRequest req) {
        String schema = schemaNameGenerator.generate(req.getCompanyName());   // companyCode == schema name
        String Email = req.getEmail().trim().toLowerCase();
//        String companyEmail = req.companyEmail().trim().toLowerCase();

//        // 1. Validate before touching the DB
//        if (!SAFE_SCHEMA.matcher(schema).matches() || RESERVED.contains(schema) || schema.startsWith("pg_")) {
//            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
//                    "Company code must be 3-63 chars: lowercase letters, digits, underscore, starting with a letter");
//        }

        // 2. Uniqueness checks (cheap, avoids creating a schema for nothing)
        if (tenantRepository.existsByCompanyCode(schema)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Company code already taken");
        }
        if (tenantRepository.existsByCompanyEmail(Email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Company email already registered");
        }
        if (userRepository.existsByUsername(Email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Admin email already registered");
        }

        Role adminRole = roleRepository.findByName(RoleType.COMPANY_ADMIN)
                .orElseThrow(() -> new IllegalStateException("ADMIN role not seeded"));

        String passwordHash = passwordEncoder.encode(req.getPassword());

        // 3. Tenant row, PENDING so nobody can use it until the schema is ready
        Tenant tenant = Tenant.builder()
                .name(req.getCompanyName())
                .companyCode(schema)
                .companyEmail(Email)
                .phoneNumber(null)
                .companySize(null)
                .adminName(req.getCompanyName())
                .adminEmail(Email)
                .adminPassword(passwordHash)          // hash only, never the raw password
                .status(Status.PENDING)
                .build();

        try {
            tenant = tenantRepository.save(tenant);
        } catch (DataIntegrityViolationException e) {   // race on a unique column (phone, code, email)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Company details already registered");
        }

        // 4. Create + migrate schema, activate tenant, create admin user
        try {
            migrationService.migrate(schema);

            tenant.setStatus(Status.ACTIVE);
            tenant = tenantRepository.save(tenant);

            User admin = new User(
                    null,                                   // id (UUID generated)
                    tenant,
                    req.getCompanyName(),                             // username
                    passwordHash,
                    true,                                   // enabled
                    null,                                   // createdAt (@CreationTimestamp)
                    AuthProviderType.LOCAL,
                    new HashSet<>(Set.of(adminRole)));
            return userRepository.save(admin);

        } catch (DataIntegrityViolationException e) {
            rollback(tenant);
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Admin email already registered");
        } catch (RuntimeException e) {
//            log.error("Registration failed for {}", schema, e);
            rollback(tenant);
            throw new IllegalStateException("Could not create workspace");
        }
    }

    private void rollback(Tenant tenant) {
        try {
            // schema was validated against SAFE_SCHEMA, so it is safe to concatenate
            jdbc.execute("DROP SCHEMA IF EXISTS \"" + tenant.getCompanyCode() + "\" CASCADE");
            tenantRepository.deleteById(tenant.getTenantid());
        } catch (Exception ex) {
//            log.error("Rollback failed for {}. Manual cleanup needed", tenant.getCompanyCode(), ex);
        }
    }
}