package com.vishwas.bms.repository;

import com.vishwas.bms.entity.Role;
import com.vishwas.bms.types.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role,Long> {

    Optional<Role> findByName(RoleType username);

    Optional<Role> findById(Long id);
}
