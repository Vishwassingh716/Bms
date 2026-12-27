package com.vishwas.bms.repository;

import com.vishwas.bms.entity.Stages;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StageRepository extends JpaRepository<Stages, UUID> {

    List<Stages> findByPipelineIdOrderByPositionAsc(UUID pipelineId);
}
