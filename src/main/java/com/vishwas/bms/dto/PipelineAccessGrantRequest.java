package com.vishwas.bms.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class PipelineAccessGrantRequest {

    @NotNull
    private UUID ownerId;

    @NotNull
    private UUID givenToEmployeeId;
}
