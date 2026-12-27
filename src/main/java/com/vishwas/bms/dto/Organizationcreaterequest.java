package com.vishwas.bms.dto;


import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class Organizationcreaterequest {

    private String name;

    @Email
    private String emailId;

    private String phoneNumber;

    private String address;

    private String categoryName;
}
