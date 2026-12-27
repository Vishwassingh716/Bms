package com.vishwas.bms.repository;


import com.vishwas.bms.entity.PipelineAccessGrant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;



public interface PipelineAccessGrantRepository extends JpaRepository<PipelineAccessGrant,UUID> {

    Optional<PipelineAccessGrant> findByOwnerIdAndGivenToEmployeeId(
            UUID ownerId,
            UUID givenToEmployeeId
    );

    List<PipelineAccessGrant> findByOwnerId(UUID ownerId);

    List<PipelineAccessGrant> findByGivenToEmployeeId(UUID employeeId);

    boolean existsByOwnerIdAndGivenToEmployeeId(
            UUID ownerId,
            UUID givenToEmployeeId
    );



    void deleteByOwnerIdAndGivenToEmployeeId(
            UUID ownerId,
            UUID givenToEmployeeId
    );
}
