package com.vishwas.bms.entity;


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

    private String designation;
    private LocalDate joiningDate;
}