package com.vishwas.bms.repository;

import com.vishwas.bms.entity.Pipeline;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PipelineRepository extends JpaRepository<Pipeline, UUID> {

    @Query("""
        SELECT DISTINCT p
        FROM Pipeline p
        WHERE
            p.ownerId = :employeeId
            OR EXISTS (
                SELECT pag.id
                FROM PipelineAccessGrant pag
                WHERE pag.ownerId = p.ownerId
                  AND pag.givenToEmployeeId = :employeeId
            )
        """)
    List<Pipeline> findAccessiblePipelines(
            UUID employeeId
    );

    @Query("""
    SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END
    FROM Pipeline p
    WHERE p.id = :pipelineId
      AND (
          p.ownerId = :employeeId
          OR EXISTS (
              SELECT pag.id
              FROM PipelineAccessGrant pag
              WHERE pag.ownerId = p.ownerId
                AND pag.givenToEmployeeId = :employeeId
          )
      )
    """)
    boolean hasAccessToPipeline(
            UUID pipelineId,
            UUID employeeId
    );
}
