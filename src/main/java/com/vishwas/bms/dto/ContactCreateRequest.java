package com.vishwas.bms.dto;

import com.vishwas.bms.types.ContactType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;


@Data
public class ContactCreateRequest {
    private String firstName;
    private String lastName;
    private String companyName;
    private String designation;

    @Email
    private String emailId;

    private String phoneNumber;
    private String instagramId;
    private String linkedinId;
    private String twitterId;
    private String address;

    @NotNull
    private ContactType type;

    private String notes;
}
