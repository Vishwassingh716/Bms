package com.vishwas.bms.dto;


import com.vishwas.bms.types.EmployeeStatusType;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse {

    private UUID id;
    private String name;
    private String emailId;
    private EmployeeStatusType status;
    private String designation;
    private LocalDate joiningDate;
}
