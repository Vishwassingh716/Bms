package com.vishwas.bms.service;

import com.vishwas.bms.dto.ActivityCreateRequest;
import com.vishwas.bms.entity.Activity;
import com.vishwas.bms.entity.ActivityType;
import com.vishwas.bms.repository.ActivityRepository;
import com.vishwas.bms.repository.ActivityTypeRepository;
import com.vishwas.bms.repository.DealRepository;
import com.vishwas.bms.repository.LeadRepository;
import com.vishwas.bms.types.ActivityStatusType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final ActivityTypeRepository activityTypeRepository;
    private final DealRepository dealRepository;
    private final LeadRepository leadRepository;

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
}