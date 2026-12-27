package com.vishwas.bms.dto;


import com.vishwas.bms.types.DealStatusType;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.Map;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DealCreateRequest {

    private String name;


    private Long budget;

    private Long dealValue;

    private LocalDate expectedClosingDate;



    private DealStatusType dealStatusType;

    private UUID leadId ;



    private UUID pipelineId;



    private UUID stageId;

    private UUID organizationId;



    private UUID createdBy ;

    private UUID ownerId ;


    private String  phoneNumber;

    private String instagramId;

    @Email
    private String emailId;

    private String linkedinId;
    private String twitterId;


    private String address;


    private String notes;



    @Min(0)
    @Max(5)
    private Integer rating;


    private Map<String, Object> customFields;


    private Map<String, LocalDateTime> deliverableFields;
}
