package com.vishwas.bms.entity;


import com.vishwas.bms.types.EmployeeStatusType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id ;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    private String name;

    @Column(nullable = false , unique = true)
    @NotBlank
    @Email
    private String emailId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmployeeStatusType status;

    private String designation;
    private LocalDate joiningDate;
}