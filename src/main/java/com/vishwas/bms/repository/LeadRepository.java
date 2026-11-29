package com.vishwas.bms.repository;

import com.vishwas.bms.entity.Leads;
import com.vishwas.bms.types.LeadVisibilityType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface LeadRepository extends JpaRepository<Leads, UUID> {

    @Query(
            value = """
            SELECT DISTINCT l
            FROM Leads l
            WHERE
                l.visibility = :publicVisibility
                OR l.ownerId = :employeeId
                OR EXISTS (
                    SELECT ls.id
                    FROM LeadShare ls
                    WHERE ls.lead = l.id
                      AND ls.employee = :employeeId
                )
                OR EXISTS (
                    SELECT lag.id
                    FROM LeadAccessGrant lag
                    WHERE lag.ownerId = l.ownerId
                      AND lag.givenToEmployeeId = :employeeId
                )
            """,
            countQuery = """
            SELECT COUNT(DISTINCT l.id)
            FROM Leads l
            WHERE
                l.visibility = :publicVisibility
                OR l.ownerId = :employeeId
                OR EXISTS (
                    SELECT ls.id
                    FROM LeadShare ls
                    WHERE ls.lead = l.id
                      AND ls.employee = :employeeId
                )
                OR EXISTS (
                    SELECT lag.id
                    FROM LeadAccessGrant lag
                    WHERE lag.ownerId = l.ownerId
                      AND lag.givenToEmployeeId = :employeeId
                )
            """
    )
    Page<Leads> findAccessibleLeads(
            UUID employeeId,
            LeadVisibilityType publicVisibility,
            Pageable pageable
    );

    List<Leads> findByVisibilityOrOwnerId(
            LeadVisibilityType visibility,
            UUID ownerId
    );

    List<Leads> findByOwnerId(UUID ownerId);

    List<Leads> findByCreatedBy(UUID createdBy);

    List<Leads> findByVisibility(LeadVisibilityType visibility);
}