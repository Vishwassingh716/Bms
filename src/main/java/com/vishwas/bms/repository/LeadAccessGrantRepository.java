package com.vishwas.bms.repository;

import com.vishwas.bms.entity.LeadAccessGrant;
import com.vishwas.bms.types.LeadAccessLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;



public interface LeadAccessGrantRepository extends JpaRepository<LeadAccessGrant,UUID> {

    Optional<LeadAccessGrant> findByOwnerIdAndGivenToEmployeeId(
            UUID ownerId,
            UUID givenToEmployeeId
    );

    List<LeadAccessGrant> findByOwnerId(UUID ownerId);

    List<LeadAccessGrant> findByGivenToEmployeeId(UUID employeeId);

    boolean existsByOwnerIdAndGivenToEmployeeId(
            UUID ownerId,
            UUID givenToEmployeeId
    );

    boolean existsByOwnerIdAndGivenToEmployeeIdAndAccessLevel(
            UUID ownerId,
            UUID givenToEmployeeId,
            LeadAccessLevel accessLevel
    );

    void deleteByOwnerIdAndGivenToEmployeeId(
            UUID ownerId,
            UUID givenToEmployeeId
    );
}
