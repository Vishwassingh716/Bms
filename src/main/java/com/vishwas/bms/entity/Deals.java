package com.vishwas.bms.entity;

import com.vishwas.bms.types.DealStatusType;
import com.vishwas.bms.types.LeadVisibilityType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.security.PrivateKey;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;



@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
public class Deals extends AbstractEntity{

    private Long budget;

    private Long dealValue;

    private LocalDate expectedClosingDate;


    @Enumerated(EnumType.STRING)
    private DealStatusType dealStatusType;

    private UUID leadId ;


    @Column(nullable = false)
    private UUID pipelineId;


    @Column(nullable = false)
    private UUID stageId;

    private UUID organizationId;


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



    @Min(0)
    @Max(5)
    private Integer rating;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "custom_fields", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> customFields = new HashMap<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "deliverable_fields", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, LocalDateTime> deliverableFields = new HashMap<>();

}
