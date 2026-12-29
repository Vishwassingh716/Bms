package com.vishwas.bms.service;

import com.vishwas.bms.dto.ActivityCreateRequest;
import com.vishwas.bms.entity.Activity;
import com.vishwas.bms.entity.ActivityType;
import com.vishwas.bms.entity.Employee;
import com.vishwas.bms.repository.*;
import com.vishwas.bms.types.ActivityStatusType;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final ActivityTypeRepository activityTypeRepository;
    private final DealRepository dealRepository;
    private final LeadRepository leadRepository;
    private final EmployeeService employeeService;
    private final PipelineRepository pipelineRepository;

    @Transactional
    public void createActivity(ActivityCreateRequest request) {

        // 1. Validate activity type name
        if (request.getActivityTypeName() == null ||
                request.getActivityTypeName().isBlank()) {
            throw new IllegalArgumentException(
                    "Activity type name is required"
            );
        }

        String typeName = request.getActivityTypeName().trim();



        // 3. Validate referenced deal or lead
        if (request.getDealId() != null &&
                !dealRepository.existsById(request.getDealId())) {
            throw new IllegalArgumentException("Deal not found");
        }

        if (request.getLeadId() != null &&
                !leadRepository.existsById(request.getLeadId())) {
            throw new IllegalArgumentException("Lead not found");
        }

        // 4. Find or create activity type
        ActivityType activityType =
                activityTypeRepository.findByNameIgnoreCase(typeName)
                        .orElseGet(() -> {

                            ActivityType newType = ActivityType.builder()
                                    .name(typeName)
                                    .icon(request.getIcon())
                                    .color(request.getColor())
                                    .active(true)
                                    .build();

                            return activityTypeRepository.save(newType);
                        });

        // 5. Prevent using an inactive activity type
        if (!Boolean.TRUE.equals(activityType.getActive())) {
            throw new IllegalArgumentException(
                    "This activity type is inactive"
            );
        }

        // 6. Create activity
        Activity activity = Activity.builder()
                .name(request.getTitle())
                .createdBy(request.getCreatedBy())
                .assignedTo(request.getAssignedTo())
                .dealId(request.getDealId())
                .leadId(request.getLeadId())
                .pipelineId(request.getPipelineId())
                .assignedAt(request.getAssignedAt())
                .activityTypeName(activityType.getName())
                .link(request.getLink())
                .notes(request.getNotes())
                .activityStatus(ActivityStatusType.PENDING)
                .build();

        activityRepository.save(activity);
    }




    @Transactional
    public Activity patchActivity(UUID activityId, JsonNode request) {

        // 1. Find activity
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() ->
                        new RuntimeException("Activity not found")
                );

        // 2. Current employee
        Employee currentEmployee = employeeService.getCurrentEmployee();
        UUID currentEmployeeId = currentEmployee.getId();

        // 3. Pipeline access permission
        UUID pipelineId = activity.getPipelineId();

        if (pipelineId == null) {
            throw new IllegalArgumentException(
                    "Activity is not associated with a pipeline"
            );
        }

        boolean hasPipelineAccess =
                pipelineRepository.hasAccessToPipeline(
                        pipelineId,
                        currentEmployeeId
                );

        if (!hasPipelineAccess) {
            throw new AccessDeniedException(
                    "You don't have permission to edit this activity"
            );
        }

        // 4. Update activity title
        if (request.has("title")) {
            activity.setName(
                    request.get("title").isNull()
                            ? null
                            : request.get("title").asText().trim()
            );

            if (activity.getName() == null ||
                    activity.getName().isBlank()) {
                throw new IllegalArgumentException(
                        "Activity title cannot be empty"
                );
            }
        }

        // 5. Update assigned employee
        if (request.has("assignedTo")) {
            activity.setAssignedTo(
                    request.get("assignedTo").isNull()
                            ? null
                            : UUID.fromString(
                            request.get("assignedTo").asText()
                    )
            );
        }

        // 6. Update scheduled date
        if (request.has("assignedAt")) {
            activity.setAssignedAt(
                    request.get("assignedAt").isNull()
                            ? null
                            : LocalDateTime.parse(
                            request.get("assignedAt").asText()
                    )
            );
        }

        // 7. Update activity type
        if (request.has("activityTypeName")) {

            if (request.get("activityTypeName").isNull()) {
                throw new IllegalArgumentException(
                        "Activity type cannot be null"
                );
            }

            String typeName = request.get("activityTypeName")
                    .asText()
                    .trim();

            if (typeName.isBlank()) {
                throw new IllegalArgumentException(
                        "Activity type name is required"
                );
            }

            ActivityType activityType =
                    activityTypeRepository.findByNameIgnoreCase(typeName)
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "Activity type not found"
                                    )
                            );

            if (!Boolean.TRUE.equals(activityType.getActive())) {
                throw new IllegalArgumentException(
                        "This activity type is inactive"
                );
            }

            activity.setActivityTypeName(activityType.getName());
        }

        // 8. Update activity status
        if (request.has("activityStatus")) {

            activity.setActivityStatus(
                    request.get("activityStatus").isNull()
                            ? null
                            : ActivityStatusType.valueOf(
                            request.get("activityStatus")
                                    .asText()
                                    .toUpperCase()
                    )
            );
        }

        // 9. Update link
        if (request.has("link")) {
            activity.setLink(
                    request.get("link").asText(null)
            );
        }

        // 10. Update notes
        if (request.has("notes")) {
            activity.setNotes(
                    request.get("notes").asText(null)
            );
        }

        return activityRepository.save(activity);
    }

}