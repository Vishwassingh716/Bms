package com.vishwas.bms.dto;

import com.vishwas.bms.types.LeadAccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LeadShareRequest {

    private UUID leadId;

    private UUID employeeId;

    private UUID sharedBy;

    private LeadAccessLevel accessLevel;

}
