package com.vishwas.bms.dto;

import com.vishwas.bms.types.LeadVisibilityType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeadCreateRequest {

    private String name;

    private String phoneNumber;

    private String instagramId;

    @Email
    private String emailId;

    private String linkedinId;

    private String twitterId;

    private String address;

    private String notes;

    private LeadVisibilityType visibility;

    @Min(0)
    @Max(5)
    private Integer rating;

    private Map<String, Object> customFields;
}
