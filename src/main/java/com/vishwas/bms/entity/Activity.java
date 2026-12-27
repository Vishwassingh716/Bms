package com.vishwas.bms.entity;


import com.vishwas.bms.types.ActivityStatusType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "activities")
public class Activity extends AbstractEntity{

    private UUID createdBy;

    private UUID assignedTo;

    private UUID dealId;

    private UUID leadId;

    private UUID pipelineId;

    private LocalDateTime assignedAt;

    private String activityTypeName;

    private String link;

    private String notes;

    private LocalDateTime completedAt;

    @Enumerated(EnumType.STRING)
    private ActivityStatusType activityStatus;

}
