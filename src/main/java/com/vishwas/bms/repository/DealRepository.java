package com.vishwas.bms.repository;

import com.vishwas.bms.entity.Deals;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DealRepository extends JpaRepository<Deals, UUID> {

    List<Deals> findByPipelineId(UUID pipelineId);
}
