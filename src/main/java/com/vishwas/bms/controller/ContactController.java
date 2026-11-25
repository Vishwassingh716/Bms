package com.vishwas.bms.controller;


import com.vishwas.bms.dto.ContactCreateRequest;
import com.vishwas.bms.entity.Contacts;
import com.vishwas.bms.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

@RestController
@RequestMapping("/contact")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    @GetMapping("/list")
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    public ResponseEntity<Page<Contacts>> getAllContacts(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {

        return ResponseEntity.ok(contactService.getAllContacts(pageable));
    }

    @PostMapping("/create")
    public ResponseEntity<Void> createContact(
            @RequestBody ContactCreateRequest request) {

        contactService.createContact(request);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    public ResponseEntity<Contacts> getContact(@PathVariable UUID id) {

        return ResponseEntity.ok(contactService.getContact(id));
    }


    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    public ResponseEntity<Contacts> patchContact(
            @PathVariable UUID id,
            @RequestBody JsonNode request) {

        return ResponseEntity.ok(contactService.patchContact(id, request));
    }
}
