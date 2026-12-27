package com.vishwas.bms.service;


import com.vishwas.bms.dto.PipelineAccessGrantRequest;
import com.vishwas.bms.dto.PipelineAccessGrantResponse;
import com.vishwas.bms.dto.PipelineRequest;
import com.vishwas.bms.dto.response.ActivityCardResponse;
import com.vishwas.bms.dto.response.DealCardResponse;
import com.vishwas.bms.dto.response.PipelineBoardResponse;
import com.vishwas.bms.dto.response.StageBoardResponse;
import com.vishwas.bms.entity.*;
import com.vishwas.bms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PipelineService {

    private final PipelineRepository pipelineRepository;
    private final EmployeeRepository employeeRepository;
    private final OrganizationRepository organizationRepository;

    private final StageRepository stagesRepository;
    private final DealRepository dealsRepository;
    private final ActivityRepository activityRepository;

    private final EmployeeService employeeService;
    private final PipelineAccessGrantRepository pipelineAccessGrantRepository;

    @Transactional(readOnly = true)
    public PipelineBoardResponse getPipelineBoard(UUID pipelineId) {


        Employee employee = employeeService.getCurrentEmployee();

        boolean isAdmin =
                "COMPANY_ADMIN".equals(employee.getDesignation());

        if (!isAdmin &&
                !pipelineRepository.hasAccessToPipeline(
                        pipelineId,
                        employee.getId())) {

            throw new AccessDeniedException(
                    "You do not have access to this pipeline"
            );
        }

        // 1. Fetch pipeline
        Pipeline pipeline = pipelineRepository.findById(pipelineId)
                .orElseThrow(() ->
                        new RuntimeException("Pipeline not found"));

        // 2. Fetch all stages
        List<Stages> stages =
                stagesRepository.findByPipelineIdOrderByPositionAsc(
                        pipelineId
                );

        // 3. Fetch all deals
        List<Deals> deals =
                dealsRepository.findByPipelineId(pipelineId);

        // 4. Collect deal IDs
        List<UUID> dealIds = deals.stream()
                .map(Deals::getId)
                .toList();

        // 5. Fetch all activities in one query
        List<Activity> activities = dealIds.isEmpty()
                ? Collections.emptyList()
                : activityRepository.findByDealIdIn(dealIds);

        // 6. Group deals by stage ID
        Map<UUID, List<Deals>> dealsByStage =
                deals.stream()
                        .collect(Collectors.groupingBy(
                                Deals::getStageId
                        ));

        // 7. Group activities by deal ID
        Map<UUID, List<Activity>> activitiesByDeal =
                activities.stream()
                        .collect(Collectors.groupingBy(
                                Activity::getDealId
                        ));

        // 8. Calculate pipeline totals
        int totalDealCount = deals.size();

        long totalDealAmount = deals.stream()
                .mapToLong(deal ->
                        deal.getDealValue() != null
                                ? deal.getDealValue()
                                : 0L
                )
                .sum();

        // 9. Build stage responses
        List<StageBoardResponse> stageResponses =
                stages.stream()
                        .map(stage -> {

                            // Get deals for current stage
                            List<Deals> stageDeals =
                                    dealsByStage.getOrDefault(
                                            stage.getId(),
                                            Collections.emptyList()
                                    );

                            // Calculate stage totals
                            int stageDealCount = stageDeals.size();

                            long stageDealAmount =
                                    stageDeals.stream()
                                            .mapToLong(deal ->
                                                    deal.getDealValue() != null
                                                            ? deal.getDealValue()
                                                            : 0L
                                            )
                                            .sum();

                            // Build deal cards
                            List<DealCardResponse> dealResponses =
                                    stageDeals.stream()
                                            .map(deal -> {

                                                // Get activities for this deal
                                                List<ActivityCardResponse>
                                                        activityResponses =
                                                        activitiesByDeal
                                                                .getOrDefault(
                                                                        deal.getId(),
                                                                        Collections.emptyList()
                                                                )
                                                                .stream()
                                                                .sorted(
                                                                        Comparator.comparing(
                                                                                Activity::getAssignedAt,
                                                                                Comparator.nullsLast(
                                                                                        Comparator.naturalOrder()
                                                                                )
                                                                        )
                                                                )
                                                                .map(this::mapActivity)
                                                                .toList();

                                                return mapDeal(
                                                        deal,
                                                        activityResponses
                                                );
                                            })
                                            .toList();

                            return StageBoardResponse.builder()
                                    .stageId(stage.getId())
                                    .stageName(stage.getName())
                                    .position(stage.getPosition())
                                    .totalDealCount(stageDealCount)
                                    .totalDealAmount(stageDealAmount)
                                    .deals(dealResponses)
                                    .build();
                        })
                        .toList();

        // 10. Build pipeline response
        return PipelineBoardResponse.builder()
                .pipelineId(pipeline.getId())
                .name(pipeline.getName())

                .ownerId(pipeline.getOwnerId())
                .ownerName(pipeline.getOwnerName())
                .ownerRole(pipeline.getOwnerRole())

                .organizationId(pipeline.getOrganizationId())
                .organizationName(pipeline.getOrganizationName())

                .totalDealCount(totalDealCount)
                .totalDealAmount(totalDealAmount)

                .stage(stageResponses)
                .build();
    }


    // Map Deals entity to DealCardResponse
    private DealCardResponse mapDeal(
            Deals deal,
            List<ActivityCardResponse> activities) {

        return DealCardResponse.builder()
                .id(deal.getId())
                .name(deal.getName())
                .budget(deal.getBudget())
                .dealValue(deal.getDealValue())
                .rating(deal.getRating())

                .leadId(deal.getLeadId())

                .phoneNumber(deal.getPhoneNumber())

                .expectingClosingDate(
                        deal.getExpectedClosingDate()
                )

                .createdAt(deal.getCreatedAt())
                .dealStatusType(deal.getDealStatusType())

                .activities(activities)
                .build();
    }


    // Map Activity entity to ActivityCardResponse
    private ActivityCardResponse mapActivity(Activity activity) {

        return ActivityCardResponse.builder()
                .id(activity.getId())
                .activityTypeName(activity.getActivityTypeName())
                .assignAt(activity.getAssignedAt())
                .icon(null)
                .activityStatus(activity.getActivityStatus())
                .build();
    }

    public Employee getCurrentEmployee() {

        UUID userId = (UUID) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }

    public void createPipeline(PipelineRequest request){

        Organization organization = organizationRepository.findById(request.getOrganizationId()).orElseThrow(() -> new RuntimeException("organization not found"));

        Employee emp = getCurrentEmployee();

        Pipeline pipeline = Pipeline.builder()
                .ownerId(emp.getId())
                .ownerName(emp.getName())
                .ownerRole(emp.getDesignation())
                .organizationId(request.getOrganizationId())
                .organizationName(organization.getName())
                .name(request.getName())
                .build();

        pipelineRepository.save(pipeline);

        return ;
    }






    public List<Pipeline> getAll() {


        Employee employee = employeeService.getCurrentEmployee();

        boolean isAdmin =
                "COMPANY_ADMIN".equals(employee.getDesignation());


        if (isAdmin) {
            return pipelineRepository.findAll();
        }

        return pipelineRepository.findAccessiblePipelines(
                employee.getId()
        );
    }



    @Transactional
    public PipelineAccessGrant grantOwnerPipelineAccess(
            PipelineAccessGrantRequest request) {

        UUID ownerId = request.getOwnerId();
        UUID givenToEmployeeId = request.getGivenToEmployeeId();

        // Validate owner
        employeeRepository.findById(ownerId)
                .orElseThrow(() ->
                        new RuntimeException("Owner employee not found"));

        // Validate employee receiving access
        employeeRepository.findById(givenToEmployeeId)
                .orElseThrow(() ->
                        new RuntimeException("Employee not found"));

        // Prevent self-grant
        if (ownerId.equals(givenToEmployeeId)) {
            throw new RuntimeException(
                    "You cannot grant pipeline access to yourself");
        }

        // Check whether grant already exists
        Optional<PipelineAccessGrant> existingGrant =
                pipelineAccessGrantRepository
                        .findByOwnerIdAndGivenToEmployeeId(
                                ownerId,
                                givenToEmployeeId
                        );

        if (existingGrant.isPresent()) {
            return existingGrant.get();
        }

        // Create new grant
        PipelineAccessGrant grant = PipelineAccessGrant.builder()
                .ownerId(ownerId)
                .givenToEmployeeId(givenToEmployeeId)
                .build();

        return pipelineAccessGrantRepository.save(grant);
    }


    // Get all employees who have access to an owner's pipelines
    @Transactional(readOnly = true)
    public List<PipelineAccessGrantResponse> getOwnerPipelineAccessGrants(
            UUID ownerId) {

        Employee owner = employeeRepository.findById(ownerId)
                .orElseThrow(() ->
                        new RuntimeException("Owner employee not found"));

        List<PipelineAccessGrant> grants =
                pipelineAccessGrantRepository.findByOwnerId(ownerId);

        List<UUID> employeeIds = grants.stream()
                .map(PipelineAccessGrant::getGivenToEmployeeId)
                .toList();

        Map<UUID, Employee> employeeMap =
                employeeRepository.findAllById(employeeIds)
                        .stream()
                        .collect(Collectors.toMap(
                                Employee::getId,
                                employee -> employee
                        ));

        return grants.stream()
                .map(grant -> {

                    Employee employee = employeeMap.get(
                            grant.getGivenToEmployeeId()
                    );

                    if (employee == null) {
                        throw new RuntimeException(
                                "Granted employee not found");
                    }

                    return PipelineAccessGrantResponse.builder()
                            .ownerId(owner.getId())
                            .givenToEmployeeId(employee.getId())
                            .employeeName(employee.getName())
                            .emailId(employee.getEmailId())
                            .createdAt(grant.getCreatedAt())
                            .build();
                })
                .toList();
    }


    // Revoke pipeline access
    @Transactional
    public void revokeOwnerPipelineAccess(
            UUID ownerId,
            UUID givenToEmployeeId) {

        boolean exists = pipelineAccessGrantRepository
                .existsByOwnerIdAndGivenToEmployeeId(
                        ownerId,
                        givenToEmployeeId
                );

        if (!exists) {
            throw new RuntimeException("Access grant not found");
        }

        pipelineAccessGrantRepository
                .deleteByOwnerIdAndGivenToEmployeeId(
                        ownerId,
                        givenToEmployeeId
                );
    }


    // Get all pipeline access grants received by an employee
    @Transactional(readOnly = true)
    public List<PipelineAccessGrant> getReceivedPipelineAccessGrants(
            UUID employeeId) {

        employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new RuntimeException("Employee not found"));

        return pipelineAccessGrantRepository
                .findByGivenToEmployeeId(employeeId);
    }
}
