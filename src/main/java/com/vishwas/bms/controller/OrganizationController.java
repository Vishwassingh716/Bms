package com.vishwas.bms.controller;

import com.vishwas.bms.dto.Organizationcreaterequest;
import com.vishwas.bms.entity.Category;
import com.vishwas.bms.entity.Organization;
import com.vishwas.bms.repository.CategoryRepository;
import com.vishwas.bms.service.CategoryService;
import com.vishwas.bms.service.OrganizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/organization")
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationService organizationService;


    // Create organization
    @PostMapping("/create")
    public ResponseEntity<String> createOrganization(
            @RequestBody Organizationcreaterequest request) {

        organizationService.createOrganization(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Organization created successfully");
    }

    // Get all organizations
    @GetMapping("/all")
    public ResponseEntity<List<Organization>> getAllOrganizations() {
        return ResponseEntity.ok(organizationService.getAll());
    }


}
