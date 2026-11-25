package com.vishwas.bms.entity;


import com.vishwas.bms.types.ContactType;
import com.vishwas.bms.types.LeadVisibilityType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


@Entity
@Getter
@Setter
@SuperBuilder
public class Leads extends AbstractEntity{



    @Column(updatable = false)
    private UUID createdBy ;
    private UUID ownerId ;

    @Column(name = "phone_number")
    private String  phoneNumber;

    private String instagramId;

    @Email
    private String emailId;

    private String linkedinId;
    private String twitterId;


    private String address;


    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LeadVisibilityType visibility = LeadVisibilityType.PUBLIC;

    @Min(0)
    @Max(5)
    private Integer rating;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "custom_fields", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> customFields = new HashMap<>();


}
