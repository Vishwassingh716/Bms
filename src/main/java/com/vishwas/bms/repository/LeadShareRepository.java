package com.vishwas.bms.repository;

import com.vishwas.bms.entity.LeadShare;
import com.vishwas.bms.types.LeadAccessLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LeadShareRepository extends JpaRepository<LeadShare, UUID> {

    Optional<LeadShare> findByLeadAndEmployee(UUID leadId, UUID employeeId);

    List<LeadShare> findByLead(UUID leadId);

    List<LeadShare> findByEmployee(UUID employeeId);

    boolean existsByLeadAndEmployee(UUID leadId, UUID employeeId);

    void deleteByLeadAndEmployee(UUID leadId, UUID employeeId);

    List<LeadShare> findByLeadAndAccessLevel(UUID leadId, LeadAccessLevel accessLevel);
}
