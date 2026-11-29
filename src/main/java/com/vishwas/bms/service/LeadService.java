package com.vishwas.bms.service;


import com.vishwas.bms.dto.*;
import com.vishwas.bms.entity.*;
import com.vishwas.bms.repository.*;
import com.vishwas.bms.types.ContactType;
import com.vishwas.bms.types.LeadAccessLevel;
import com.vishwas.bms.types.LeadVisibilityType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class LeadService {

    private final LeadRepository leadRepository;

    private final EmployeeRepository employeeRepository;

    private final ContactRepository contactRepository;

    private final LeadShareRepository leadShareRepository;

    private final LeadAccessGrantRepository leadAccessGrantRepository;

    private final ObjectMapper objectMapper;


    public Employee getCurrentEmployee() {

        UUID userId = (UUID) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }

    public Page<LeadResponse> getLeads(int page, int size) {

        Employee employee = getCurrentEmployee();

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.max(1, Math.min(size, 100)),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<Leads> leadsPage;

        // Admin access
        if ("COMPANY_ADMIN".equals(employee.getDesignation())) {
            leadsPage = leadRepository.findAll(pageable);
        } else {
            leadsPage = leadRepository.findAccessibleLeads(
                    employee.getId(),
                    LeadVisibilityType.PUBLIC,
                    pageable
            );
        }

        // Collect creator and owner IDs from the current page
        Set<UUID> employeeIds = leadsPage.getContent()
                .stream()
                .flatMap(lead -> Stream.of(
                        lead.getCreatedBy(),
                        lead.getOwnerId()
                ))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // Fetch employees in a single query
        Map<UUID, Employee> employeeMap = employeeRepository
                .findAllById(employeeIds)
                .stream()
                .collect(Collectors.toMap(
                        Employee::getId,
                        Function.identity()
                ));

        return leadsPage.map(lead -> LeadResponse.builder()
                .id(lead.getId())
                .name(lead.getName())
                .createdBy(mapEmployee(employeeMap.get(lead.getCreatedBy())))
                .owner(mapEmployee(employeeMap.get(lead.getOwnerId())))
                .phoneNumber(lead.getPhoneNumber())
                .instagramId(lead.getInstagramId())
                .emailId(lead.getEmailId())
                .linkedinId(lead.getLinkedinId())
                .twitterId(lead.getTwitterId())
                .address(lead.getAddress())
                .notes(lead.getNotes())
                .visibility(lead.getVisibility())
                .rating(lead.getRating())
                .customFields(lead.getCustomFields())
                .createdAt(lead.getCreatedAt())
                .updatedAt(lead.getUpdatedAt())
                .build());
    }

    private EmployeeResponse mapEmployee(Employee employee) {

        if (employee == null) {
            return null;
        }

        return new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getEmailId(),
                employee.getStatus(),
                employee.getDesignation(),
                employee.getJoiningDate()
        );
    }

    public Leads createLead(LeadCreateRequest request) {

        UUID employeeId = getCurrentEmployee().getId();

        Leads lead = Leads.builder()
                .name(request.getName())
                .createdBy(employeeId)
                .ownerId(employeeId)
                .phoneNumber(request.getPhoneNumber())
                .instagramId(request.getInstagramId())
                .emailId(request.getEmailId())
                .linkedinId(request.getLinkedinId())
                .twitterId(request.getTwitterId())
                .address(request.getAddress())
                .notes(request.getNotes())
                .visibility(
                        request.getVisibility() != null
                                ? request.getVisibility()
                                : LeadVisibilityType.PUBLIC
                )
                .rating(request.getRating())
                .customFields(request.getCustomFields())
                .build();


        Contacts contact = Contacts.builder()
                .createdBy(employeeId)
                .firstName(request.getName())
                .instagramId(request.getInstagramId())
                .emailId(request.getEmailId())
                .phoneNumber(request.getPhoneNumber())
                .linkedinId(request.getLinkedinId())
                .twitterId(request.getTwitterId())
                .address(request.getAddress())
                .type(ContactType.LEAD)
                .notes(request.getNotes()).build();

        contactRepository.save(contact);

        return leadRepository.save(lead);
    }



    private LeadResponse mapLeadResponse(Leads lead) {

        Employee owner = lead.getOwnerId() == null
                ? null
                : employeeRepository.findById(lead.getOwnerId()).orElse(null);

        Employee creator = lead.getCreatedBy() == null
                ? null
                : employeeRepository.findById(lead.getCreatedBy()).orElse(null);

        return LeadResponse.builder()
                .id(lead.getId())
                .name(lead.getName())
                .createdBy(mapEmployee(creator))
                .owner(mapEmployee(owner))
                .phoneNumber(lead.getPhoneNumber())
                .instagramId(lead.getInstagramId())
                .emailId(lead.getEmailId())
                .linkedinId(lead.getLinkedinId())
                .twitterId(lead.getTwitterId())
                .address(lead.getAddress())
                .notes(lead.getNotes())
                .visibility(lead.getVisibility())
                .rating(lead.getRating())
                .customFields(lead.getCustomFields())
                .createdAt(lead.getCreatedAt())
                .updatedAt(lead.getUpdatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public LeadResponse getLeadDetail(UUID leadId) {

        Employee currentEmployee = getCurrentEmployee();

        Leads lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Lead not found"));

        boolean isAdmin = "COMPANY_ADMIN".equals(currentEmployee.getDesignation());

        if (!isAdmin) {

            boolean isPublic = lead.getVisibility() == LeadVisibilityType.PUBLIC;

            boolean isOwner = Objects.equals(
                    lead.getOwnerId(),
                    currentEmployee.getId()
            );

            boolean isDirectlyShared = leadShareRepository
                    .existsByLeadAndEmployee(leadId, currentEmployee.getId());

            boolean hasOwnerAccess = leadAccessGrantRepository
                    .existsByOwnerIdAndGivenToEmployeeId(
                            lead.getOwnerId(),
                            currentEmployee.getId()
                    );

            boolean isAccessible = isPublic
                    || isOwner
                    || isDirectlyShared
                    || hasOwnerAccess;

            if (!isAccessible) {
                throw new RuntimeException("You don't have access to this lead");
            }
        }

        return mapLeadResponse(lead);
    }


    @Transactional
    public LeadShare shareLead(
            UUID leadId,
            UUID employeeId,
            LeadAccessLevel accessLevel
    ) {

        Employee currentEmployee = getCurrentEmployee();

        // Validate access level
        if (accessLevel == null) {
            throw new RuntimeException("Access level is required");
        }

        // Find lead
        Leads lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Lead not found"));

        boolean isAdmin = "COMPANY_ADMIN".equals(
                currentEmployee.getDesignation()
        );

        boolean isOwner = lead.getOwnerId() != null
                && lead.getOwnerId().equals(currentEmployee.getId());

        // Only admin or lead owner can share
        if (!isAdmin && !isOwner) {
            throw new RuntimeException(
                    "You are not allowed to share this lead"
            );
        }

        // Find target employee
        Employee targetEmployee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        // Prevent sharing with yourself
        if (currentEmployee.getId().equals(targetEmployee.getId())) {
            throw new RuntimeException("You cannot share a lead with yourself");
        }

        // Prevent sharing with lead owner
        if (lead.getOwnerId() != null
                && lead.getOwnerId().equals(targetEmployee.getId())) {
            throw new RuntimeException("Lead is already owned by this employee");
        }

        // Existing share: update access level
        LeadShare existingShare = leadShareRepository
                .findByLeadAndEmployee(leadId, employeeId)
                .orElse(null);

        if (existingShare != null) {

            existingShare.setAccessLevel(accessLevel);

            return leadShareRepository.save(existingShare);
        }

        // New share
        LeadShare leadShare = new LeadShare();

        leadShare.setLead(leadId);
        leadShare.setEmployee(employeeId);
        leadShare.setAccessLevel(accessLevel);
        leadShare.setSharedBy(currentEmployee.getId());

        return leadShareRepository.save(leadShare);
    }


    @Transactional
    public LeadAccessGrant grantOwnerLeadAccess(
            UUID ownerId,
            UUID givenToEmployeeId,
            LeadAccessLevel accessLevel
    ) {
        if (accessLevel == null) {
            throw new RuntimeException("Access level is required");
        }

        Employee owner = employeeRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Lead owner not found"));

        Employee recipient = employeeRepository.findById(givenToEmployeeId)
                .orElseThrow(() -> new RuntimeException("Recipient employee not found"));

        if (owner.getId().equals(recipient.getId())) {
            throw new RuntimeException("Owner cannot be granted access to their own leads");
        }

        LeadAccessGrant existingGrant = leadAccessGrantRepository
                .findByOwnerIdAndGivenToEmployeeId(ownerId, givenToEmployeeId)
                .orElse(null);

        if (existingGrant != null) {
            existingGrant.setAccessLevel(accessLevel);
            return leadAccessGrantRepository.save(existingGrant);
        }

        return leadAccessGrantRepository.save(
                LeadAccessGrant.builder()
                        .ownerId(ownerId)
                        .givenToEmployeeId(givenToEmployeeId)
                        .accessLevel(accessLevel)
                        .build()
        );
    }



    @Transactional
    public void revokeOwnerLeadAccess(UUID ownerId, UUID givenToEmployeeId) {

        LeadAccessGrant grant = leadAccessGrantRepository
                .findByOwnerIdAndGivenToEmployeeId(ownerId, givenToEmployeeId)
                .orElseThrow(() -> new RuntimeException("Access grant not found"));

        leadAccessGrantRepository.delete(grant);
    }


    @Transactional(readOnly = true)
    public List<LeadAccessGrantResponse> getOwnerLeadAccessGrants(UUID ownerId) {

        employeeRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        List<LeadAccessGrant> grants =
                leadAccessGrantRepository.findByOwnerId(ownerId);

        if (grants.isEmpty()) {
            return List.of();
        }

        List<UUID> employeeIds = grants.stream()
                .map(LeadAccessGrant::getGivenToEmployeeId)
                .distinct()
                .toList();

        Map<UUID, Employee> employeeMap = employeeRepository.findAllById(employeeIds)
                .stream()
                .collect(Collectors.toMap(Employee::getId, employee -> employee));

        return grants.stream()
                .map(grant -> {
                    Employee employee = employeeMap.get(grant.getGivenToEmployeeId());

                    if (employee == null) {
                        throw new RuntimeException(
                                "Employee not found for access grant: "
                                        + grant.getGivenToEmployeeId()
                        );
                    }

                    return LeadAccessGrantResponse.builder()
                            .ownerId(grant.getOwnerId())
                            .givenToEmployeeId(grant.getGivenToEmployeeId())
                            .employeeName(employee.getName())
                            .emailId(employee.getEmailId())
                            .accessLevel(grant.getAccessLevel())
                            .build();
                })
                .toList();
    }


    @Transactional
    public Leads patchLead(UUID leadId, JsonNode request) {

        Leads lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Lead not found"));

        Employee currentEmployee = getCurrentEmployee();
        UUID currentEmployeeId = currentEmployee.getId();

        // Owner permission
        boolean isOwner = Objects.equals(lead.getOwnerId(), currentEmployeeId);

        // Direct LeadShare permission
        Optional<LeadShare> directShare =
                leadShareRepository.findByLeadAndEmployee(leadId, currentEmployeeId);

        boolean hasDirectEditAccess = directShare
                .map(share -> share.getAccessLevel() == LeadAccessLevel.EDIT)
                .orElse(false);

        // Owner-level access grant permission
        boolean hasOwnerEditAccess = leadAccessGrantRepository
                .existsByOwnerIdAndGivenToEmployeeIdAndAccessLevel(
                        lead.getOwnerId(),
                        currentEmployeeId,
                        LeadAccessLevel.EDIT
                );

        if (!isOwner && !hasDirectEditAccess && !hasOwnerEditAccess) {
            throw new AccessDeniedException(
                    "You don't have permission to edit this lead"
            );
        }

        if (request.has("name"))
            lead.setName(request.get("name").asText(null));

        if (request.has("phoneNumber"))
            lead.setPhoneNumber(request.get("phoneNumber").asText(null));

        if (request.has("instagramId"))
            lead.setInstagramId(request.get("instagramId").asText(null));

        if (request.has("emailId"))
            lead.setEmailId(request.get("emailId").asText(null));

        if (request.has("linkedinId"))
            lead.setLinkedinId(request.get("linkedinId").asText(null));

        if (request.has("twitterId"))
            lead.setTwitterId(request.get("twitterId").asText(null));

        if (request.has("address"))
            lead.setAddress(request.get("address").asText(null));

        if (request.has("notes"))
            lead.setNotes(request.get("notes").asText(null));

        if (request.has("visibility") && !request.get("visibility").isNull()) {
            lead.setVisibility(
                    LeadVisibilityType.valueOf(request.get("visibility").asText())
            );
        }

        if (request.has("rating") && !request.get("rating").isNull()) {
            int rating = request.get("rating").asInt();

            if (rating < 0 || rating > 5) {
                throw new IllegalArgumentException("Rating must be between 0 and 5");
            }

            lead.setRating(rating);
        }

        // Merge custom fields rather than replacing the entire JSONB object
        if (request.has("customFields") && request.get("customFields").isObject()) {

            Map<String, Object> incomingFields = objectMapper.convertValue(
                    request.get("customFields"),
                    new TypeReference<Map<String, Object>>() {}
            );

            lead.setCustomFields(incomingFields);
        }

        return leadRepository.save(lead);
    }


    public List<LeadShare> getLeadShares(UUID leadId) {

        Employee currentEmployee = getCurrentEmployee();

        Leads lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Lead not found"));

        boolean isAdmin = "COMPANY_ADMIN".equals(
                currentEmployee.getDesignation()
        );

        boolean isOwner = lead.getOwnerId() != null
                && lead.getOwnerId().equals(currentEmployee.getId());

        // Only admin or lead owner can share
        if (!isAdmin && !isOwner) {
            throw new RuntimeException(
                    "You are not allowed to share this lead"
            );
        }
        return leadShareRepository.findByLead(leadId);
    }



    @Transactional
    public LeadShare updateLeadShare(
            UUID leadId,
            UUID employeeId,
            LeadShareRequest request) {

        LeadShare share = leadShareRepository
                .findByLeadAndEmployee(leadId, employeeId)
                .orElseThrow(() -> new RuntimeException("Lead share not found"));

        Employee currentEmployee = getCurrentEmployee();

        Leads lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Lead not found"));

        boolean isAdmin = "COMPANY_ADMIN".equals(
                currentEmployee.getDesignation()
        );

        boolean isOwner = lead.getOwnerId() != null
                && lead.getOwnerId().equals(currentEmployee.getId());

        // Only admin or lead owner can share
        if (!isAdmin && !isOwner) {
            throw new RuntimeException(
                    "You are not allowed to share this lead"
            );
        }

        if (request.getAccessLevel() == null) {
            throw new IllegalArgumentException("Access level is required");
        }

        share.setAccessLevel(request.getAccessLevel());

        return leadShareRepository.save(share);
    }

    @Transactional
    public void removeLeadShare(UUID leadId, UUID employeeId) {

        Employee currentEmployee = getCurrentEmployee();

        Leads lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Lead not found"));

        boolean isAdmin = "COMPANY_ADMIN".equals(
                currentEmployee.getDesignation()
        );

        boolean isOwner = lead.getOwnerId() != null
                && lead.getOwnerId().equals(currentEmployee.getId());

        // Only admin or lead owner can share
        if (!isAdmin && !isOwner) {
            throw new RuntimeException(
                    "You are not allowed to share this lead"
            );
        }

        if (!leadShareRepository.existsByLeadAndEmployee(leadId, employeeId)) {
            throw new RuntimeException("Lead share not found");
        }

        leadShareRepository.deleteByLeadAndEmployee(leadId, employeeId);
    }

}
