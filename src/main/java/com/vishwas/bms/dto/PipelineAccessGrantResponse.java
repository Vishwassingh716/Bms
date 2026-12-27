package com.vishwas.bms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PipelineAccessGrantResponse {

    private UUID ownerId;

    private UUID givenToEmployeeId;

    private String employeeName;

    private String emailId;

    private Instant createdAt;
}
