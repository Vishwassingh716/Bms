package com.vishwas.bms.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterTenantRequest{
    @NotBlank @Size(max = 200) String companyName;
    @NotBlank @Email @Size(max = 255) String email;
    @NotBlank @Size(min = 8, max = 72) String password ;  // 72 = bcrypt's byte limit
}