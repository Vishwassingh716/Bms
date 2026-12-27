package com.vishwas.bms.repository;

import com.vishwas.bms.entity.Category;
import com.vishwas.bms.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    boolean existsByName(String name);

    Optional<Category> findByName(String name);
}
