package com.vishwas.bms.dto;

import com.vishwas.bms.types.LeadAccessLevel;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeadAccessGrantRequest {

    @NotNull
    private UUID ownerId;

    @NotNull
    private UUID givenToEmployeeId;

    @NotNull
    private LeadAccessLevel accessLevel;
}