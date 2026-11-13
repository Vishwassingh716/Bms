package com.vishwas.bms.repository;

import com.vishwas.bms.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    Optional<Employee> findByUserId(UUID userId);


    Optional<Employee> findByEmailId(String emailId);

    boolean existsByEmailId(String emailId);

    boolean existsByUserId(UUID userId);
}