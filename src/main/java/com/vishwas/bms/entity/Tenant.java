package com.vishwas.bms.entity;


import com.vishwas.bms.types.CompanySize;
import com.vishwas.bms.types.Status;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.util.UUID;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "tenants" , schema = "public")
public class Tenant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID tenantid;

    @Column(name = "name")
    private String name;

    @Column(name = "company_code" , unique = true ,updatable = false)
    private String companyCode;

    @Column(name = "phone_number", length = 20, unique = true)
    @Pattern(regexp = "^\\+?[1-9]\\d{7,14}$", message = "Invalid phone number")
    private String phoneNumber;


    @Column(name = "company_email", unique = true , nullable = false)
    @NotBlank(message = "email is required")
    @Email(message = "Invalid email address")
    private String companyEmail;



    @Column(name = "admin_email", unique = true , nullable = false)
    @NotBlank(message = "email is required")
    @Email(message = "Invalid email address")
    private String adminEmail;


    @Column(name = "admin_name" , nullable = false )
    private String adminName;


    @Column(name = "admin_password",nullable = false)
    private String adminPassword;

    @CreationTimestamp
    @Column(nullable = false , updatable = false)
    private LocalDate createdAt;


    @Enumerated(EnumType.STRING)
    @Column(name = "company_size", length = 20)
    private CompanySize companySize;


    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private Status status;

    @Column(name = "is_verified")
    private boolean isVerified;

}
