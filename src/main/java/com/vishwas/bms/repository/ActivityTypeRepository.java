package com.vishwas.bms.repository;

import com.vishwas.bms.entity.ActivityType;
import com.vishwas.bms.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ActivityTypeRepository extends JpaRepository<ActivityType, UUID> {
    boolean existsByNameIgnoreCase(String name);

    Optional<ActivityType> findByNameIgnoreCase(String name);
}
