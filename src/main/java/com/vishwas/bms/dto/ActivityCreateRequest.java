package com.vishwas.bms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivityCreateRequest {

    @NotBlank
    private String title;

    private UUID createdBy;

    private UUID assignedTo;

    private UUID dealId;

    private UUID leadId;
    private UUID pipelineId;

    private LocalDateTime assignedAt;

    @NotBlank
    private String activityTypeName;

    private String icon;

    private String color;

    private String link;

    private String notes;
}
