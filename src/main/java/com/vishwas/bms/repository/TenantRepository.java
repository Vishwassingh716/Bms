package com.vishwas.bms.repository;

import com.vishwas.bms.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    boolean existsByCompanyCode(String code);

    Tenant findByCompanyCode(String code);
    boolean existsByCompanyEmail(String email);

    Tenant findByCompanyEmail(String email);

    @Query("SELECT t.companyCode FROM Tenant t")
    List<String> findAllSchemas();

}

