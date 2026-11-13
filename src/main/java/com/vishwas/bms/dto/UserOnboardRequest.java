package com.vishwas.bms.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;



@Data
public class UserOnboardRequest {

    @NotBlank
    @Email
    private String emailId;

    @NotNull
    private String name;

    @NotNull
    private Long roleId;
}
