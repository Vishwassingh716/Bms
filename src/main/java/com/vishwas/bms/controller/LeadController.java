package com.vishwas.bms.controller;


import com.vishwas.bms.dto.*;
import com.vishwas.bms.entity.LeadAccessGrant;
import com.vishwas.bms.entity.LeadShare;
import com.vishwas.bms.entity.Leads;
import com.vishwas.bms.service.LeadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/Leads")
@RequiredArgsConstructor
public class LeadController {

    private final LeadService leadService;

    @PostMapping("/create")
    public ResponseEntity<Leads> createLead(
            @Valid @RequestBody LeadCreateRequest request) {

        Leads lead = leadService.createLead(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(lead);
    }


    @GetMapping("/list")
    public Page<LeadResponse> getLeads(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size
    ) {
        return leadService.getLeads(page, size);
    }


    @GetMapping("/{leadId}")
    public LeadResponse getLeadDetail(@PathVariable UUID leadId) {
        return leadService.getLeadDetail(leadId);
    }

    @PostMapping("/share")
    public LeadShare shareLead(@Valid @RequestBody LeadShareRequest request) {

        return leadService.shareLead(
                request.getLeadId(),
                request.getEmployeeId(),
                request.getAccessLevel()
        );
    }

    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    @PostMapping("/grant-access")
    public LeadAccessGrant grantOwnerLeadAccess(
            @Valid @RequestBody LeadAccessGrantRequest request
    ) {
        return leadService.grantOwnerLeadAccess(
                request.getOwnerId(),
                request.getGivenToEmployeeId(),
                request.getAccessLevel()
        );
    }

    @DeleteMapping("access-revoke/{ownerId}/{givenToEmployeeId}")
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    public void revokeOwnerLeadAccess(
            @PathVariable UUID ownerId,
            @PathVariable UUID givenToEmployeeId
    ) {
        leadService.revokeOwnerLeadAccess(ownerId, givenToEmployeeId);
    }


    @GetMapping("/access-grants/{ownerId}")
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    public List<LeadAccessGrantResponse> getOwnerLeadAccessGrants(
            @PathVariable UUID ownerId) {

        return leadService.getOwnerLeadAccessGrants(ownerId);
    }


    @PatchMapping("/{id}")
    public ResponseEntity<Leads> patchLead(
            @PathVariable UUID id,
            @RequestBody JsonNode request) {

        return ResponseEntity.ok(leadService.patchLead(id, request));
    }






    @GetMapping("/share/{leadId}")
    public ResponseEntity<List<LeadShare>> getLeadShares(
            @PathVariable UUID leadId) {

        return ResponseEntity.ok(leadService.getLeadShares(leadId));
    }


    @PatchMapping("/share/{leadId}/{employeeId}")
    public ResponseEntity<LeadShare> updateLeadShare(
            @PathVariable UUID leadId,
            @PathVariable UUID employeeId,
            @RequestBody LeadShareRequest request) {

        return ResponseEntity.ok(
                leadService.updateLeadShare(leadId, employeeId, request)
        );
    }


    @DeleteMapping("/share/{leadId}/{employeeId}")
    public ResponseEntity<Void> removeLeadShare(
            @PathVariable UUID leadId,
            @PathVariable UUID employeeId) {

        leadService.removeLeadShare(leadId, employeeId);

        return ResponseEntity.noContent().build();
    }
}
