package com.vishwas.bms.repository;

import com.vishwas.bms.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ActivityRepository extends JpaRepository<Activity, UUID> {

    List<Activity> findByDealIdIn(Collection<UUID> dealIds);

    List<Activity> findByDealId(UUID dealId);

}
