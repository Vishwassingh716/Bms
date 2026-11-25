package com.vishwas.bms.repository;

import com.vishwas.bms.entity.Contacts;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ContactRepository extends JpaRepository<Contacts,UUID> {

}
