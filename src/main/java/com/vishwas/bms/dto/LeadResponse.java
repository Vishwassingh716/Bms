package com.vishwas.bms.dto;

import com.vishwas.bms.types.LeadVisibilityType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadResponse {

    private UUID id;
    private String name;

    private EmployeeResponse createdBy;
    private EmployeeResponse owner;

    private String phoneNumber;
    private String instagramId;
    private String emailId;
    private String linkedinId;
    private String twitterId;

    private String address;
    private String notes;

    private LeadVisibilityType visibility;
    private Integer rating;

    private Map<String, Object> customFields;

    private Instant createdAt;
    private Instant updatedAt;
}
