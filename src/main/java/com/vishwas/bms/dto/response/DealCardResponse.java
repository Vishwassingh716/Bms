package com.vishwas.bms.dto.response;


import com.vishwas.bms.types.DealStatusType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DealCardResponse {

    private UUID id;
    private String name;
    private Long budget;
    private Long dealValue;
    private Integer rating;
    private UUID leadId;
    private String leadName;
    private String phoneNumber;
    private LocalDate expectingClosingDate;
    private Instant createdAt;
    private DealStatusType dealStatusType;

    private List<ActivityCardResponse> activities;
}
