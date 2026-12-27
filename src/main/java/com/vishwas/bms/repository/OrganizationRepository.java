package com.vishwas.bms.repository;

import com.vishwas.bms.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrganizationRepository extends JpaRepository<Organization, UUID> {

    Optional<Organization> findByEmailId(String emailId);
    Optional<Organization> findByPhoneNumber(String emailId);
}
