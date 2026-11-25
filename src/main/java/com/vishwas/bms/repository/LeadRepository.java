package com.vishwas.bms.repository;


import com.vishwas.bms.entity.Leads;
import com.vishwas.bms.types.LeadVisibilityType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LeadRepository extends JpaRepository<Leads, UUID> {

    // Public leads + leads owned by the current employee
    List<Leads> findByVisibilityOrOwnerId(
            LeadVisibilityType visibility,
            UUID ownerId
    );

    // Leads owned by an employee
    List<Leads> findByOwnerId(UUID ownerId);

    // Leads created by an employee
    List<Leads> findByCreatedBy(UUID createdBy);

    // Leads by visibility
    List<Leads> findByVisibility(LeadVisibilityType visibility);
}
