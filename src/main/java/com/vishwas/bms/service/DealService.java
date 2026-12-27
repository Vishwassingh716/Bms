package com.vishwas.bms.service;


import com.vishwas.bms.dto.DealCreateRequest;
import com.vishwas.bms.dto.response.DealDetailResponse;
import com.vishwas.bms.entity.*;
import com.vishwas.bms.repository.*;
import com.vishwas.bms.types.DealStatusType;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.type.TypeReference;
@Service
@RequiredArgsConstructor
public class DealService {

    private final DealRepository dealRepository;
    private final EmployeeRepository employeeRepository;
    private final DealRepository dealsRepository;
    private final PipelineRepository pipelineRepository;
    private final ObjectMapper objectMapper;
    private final StageRepository stageRepository;
    private final OrganizationRepository organizationRepository;

    private final ActivityRepository activityRepository;

    public Employee getCurrentEmployee() {

        UUID userId = (UUID) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }

    public Deals createDeal(DealCreateRequest request){

        Employee employee = getCurrentEmployee();

        Deals deal = Deals.builder()
                .name(request.getName())
                .budget(request.getBudget())
                .dealValue(request.getDealValue())
                .dealStatusType(DealStatusType.OPEN)
                .address(request.getAddress())
                .createdBy(employee.getId())
                .customFields(request.getCustomFields())
                .deliverableFields(request.getDeliverableFields())
                .emailId(request.getEmailId())
                .expectedClosingDate(request.getExpectedClosingDate())
                .instagramId(request.getInstagramId())
                .leadId(request.getLeadId())
                .linkedinId(request.getLinkedinId())
                .notes(request.getNotes())
                .organizationId(request.getOrganizationId())
                .ownerId(request.getOwnerId())
                .phoneNumber(request.getPhoneNumber())
                .pipelineId(request.getPipelineId())
                .rating(request.getRating())
                .stageId(request.getStageId())
                .twitterId(request.getTwitterId())
                .build();

        return dealRepository.save(deal);
    }


    @Transactional
    public Deals patchDeal(UUID dealId, JsonNode request) {

        Deals deal = dealsRepository.findById(dealId)
                .orElseThrow(() -> new RuntimeException("Deal not found"));

        Employee currentEmployee = getCurrentEmployee();
        UUID currentEmployeeId = currentEmployee.getId();

        // 1. Deal owner permission


        // 2. Pipeline access permission
        boolean hasPipelineAccess =
                pipelineRepository.hasAccessToPipeline(
                        deal.getPipelineId(),
                        currentEmployeeId
                );

        if ( !hasPipelineAccess) {
            throw new AccessDeniedException(
                    "You don't have permission to edit this deal"
            );
        }

        // 3. Basic deal fields

        if (request.has("budget")) {
            deal.setBudget(
                    request.get("budget").isNull()
                            ? null
                            : request.get("budget").asLong()
            );
        }

        if (request.has("dealValue")) {
            deal.setDealValue(
                    request.get("dealValue").isNull()
                            ? null
                            : request.get("dealValue").asLong()
            );
        }

        if (request.has("expectedClosingDate")) {
            deal.setExpectedClosingDate(
                    request.get("expectedClosingDate").isNull()
                            ? null
                            : LocalDate.parse(
                            request.get("expectedClosingDate").asText()
                    )
            );
        }

        if (request.has("dealStatusType")) {
            deal.setDealStatusType(
                    request.get("dealStatusType").isNull()
                            ? null
                            : DealStatusType.valueOf(
                            request.get("dealStatusType").asText()
                    )
            );
        }

        // 4. Contact information

        if (request.has("phoneNumber")) {
            deal.setPhoneNumber(
                    request.get("phoneNumber").asText(null)
            );
        }

        if (request.has("emailId")) {
            deal.setEmailId(
                    request.get("emailId").asText(null)
            );
        }

        if (request.has("instagramId")) {
            deal.setInstagramId(
                    request.get("instagramId").asText(null)
            );
        }

        if (request.has("linkedinId")) {
            deal.setLinkedinId(
                    request.get("linkedinId").asText(null)
            );
        }

        if (request.has("twitterId")) {
            deal.setTwitterId(
                    request.get("twitterId").asText(null)
            );
        }

        if (request.has("address")) {
            deal.setAddress(
                    request.get("address").asText(null)
            );
        }

        if (request.has("notes")) {
            deal.setNotes(
                    request.get("notes").asText(null)
            );
        }


        // Update deal stage
        if (request.has("stageId") && !request.get("stageId").isNull()) {

            UUID newStageId = UUID.fromString(
                    request.get("stageId").asString()
            );

            Stages newStage = stageRepository.findById(newStageId)
                    .orElseThrow(() ->
                            new RuntimeException("Stage not found")
                    );

            // Ensure stage belongs to the same pipeline
            if (!newStage.getPipelineId().equals(deal.getPipelineId())) {
                throw new IllegalArgumentException(
                        "Stage does not belong to this pipeline"
                );
            }

            deal.setStageId(newStageId);
        }
        // 5. Rating validation

        if (request.has("rating")) {

            if (request.get("rating").isNull()) {
                deal.setRating(null);
            } else {

                int rating = request.get("rating").asInt();

                if (rating < 0 || rating > 5) {
                    throw new IllegalArgumentException(
                            "Rating must be between 0 and 5"
                    );
                }

                deal.setRating(rating);
            }
        }

        // 6. Merge custom JSONB fields

        if (request.has("customFields")
                && request.get("customFields").isObject()) {

            Map<String, Object> incomingFields =
                    objectMapper.convertValue(
                            request.get("customFields"),
                            new TypeReference<Map<String, Object>>() {}
                    );

            Map<String, Object> mergedFields =
                    new HashMap<>(deal.getCustomFields());

            mergedFields.putAll(incomingFields);

            deal.setCustomFields(mergedFields);
        }

        // 7. Merge deliverable JSONB fields

        if (request.has("deliverableFields")
                && request.get("deliverableFields").isObject()) {

            Map<String, LocalDateTime> incomingFields =
                    objectMapper.convertValue(
                            request.get("deliverableFields"),
                            new TypeReference<Map<String, LocalDateTime>>() {}
                    );

            Map<String, LocalDateTime> mergedFields =
                    new HashMap<>(deal.getDeliverableFields());

            mergedFields.putAll(incomingFields);

            deal.setDeliverableFields(mergedFields);
        }

        return dealsRepository.save(deal);
    }




    @Transactional(readOnly = true)
    public DealDetailResponse getDealDetail(UUID dealId) {

        // 1. Fetch deal
        Deals deal = dealsRepository.findById(dealId)
                .orElseThrow(() ->
                        new RuntimeException("Deal not found")
                );

        // 2. Current employee
        Employee currentEmployee = getCurrentEmployee();
        UUID currentEmployeeId = currentEmployee.getId();

        // 3. Check access
        boolean isOwner = Objects.equals(
                deal.getOwnerId(),
                currentEmployeeId
        );

        boolean hasPipelineAccess =
                pipelineRepository.hasAccessToPipeline(
                        deal.getPipelineId(),
                        currentEmployeeId
                );

        if (!isOwner && !hasPipelineAccess) {
            throw new AccessDeniedException(
                    "You don't have permission to view this deal"
            );
        }

        // 4. Fetch pipeline
        Pipeline pipeline = pipelineRepository.findById(
                deal.getPipelineId()
        ).orElseThrow(() ->
                new RuntimeException("Pipeline not found")
        );

        // 5. Fetch organization
        Organization organization = organizationRepository.findById(
                deal.getOrganizationId()
        ).orElseThrow(() ->
                new RuntimeException("Organization not found")
        );

        // 6. Fetch stage
        Stages stage = stageRepository.findById(
                deal.getStageId()
        ).orElseThrow(() ->
                new RuntimeException("Stage not found")
        );

        // 7. Fetch activities
        List<Activity> activities =
                activityRepository.findByDealId(dealId);

        // 8. Build response
        return DealDetailResponse.builder()
                .deal(deal)
                .pipelineName(pipeline.getName())
                .organizationName(organization.getName())
                .stageName(stage.getName())
                .activities(activities)
                .build();
    }



}
