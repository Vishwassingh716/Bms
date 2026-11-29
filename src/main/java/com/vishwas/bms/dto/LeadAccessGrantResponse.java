package com.vishwas.bms.dto;


import com.vishwas.bms.types.LeadAccessLevel;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class LeadAccessGrantResponse {

    private UUID ownerId;
    private UUID givenToEmployeeId;

    private String employeeName;
    private String emailId;

    private LeadAccessLevel accessLevel;
}