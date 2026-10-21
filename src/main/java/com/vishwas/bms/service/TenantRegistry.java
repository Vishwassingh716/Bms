package com.vishwas.bms.service;


import com.vishwas.bms.entity.Tenant;
import com.vishwas.bms.repository.TenantRepository;
import com.vishwas.bms.types.Status;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TenantRegistry {

    private final TenantRepository tenantRepository;

    private final Map<UUID, String> cache =
            new ConcurrentHashMap<>();

    public TenantRegistry(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    public String schemaFor(UUID tenantId) {
        if (tenantId == null) {
            throw new IllegalArgumentException(
                    "Tenant ID must not be null");
        }

        return cache.computeIfAbsent(tenantId, id -> {
            Tenant tenant = tenantRepository.findById(id)
                    .filter(t -> t.getStatus() == Status.ACTIVE)
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "Unknown or inactive tenant"));

            String schemaName = tenant.getCompanyCode();

            if (schemaName == null ||
                    !schemaName.matches(
                            "^[a-z][a-z0-9_]{0,62}$")) {
                throw new IllegalStateException(
                        "Invalid tenant schema configuration");
            }

            return schemaName;
        });
    }

    public void evict(UUID tenantId) {
        cache.remove(tenantId);
    }
}

