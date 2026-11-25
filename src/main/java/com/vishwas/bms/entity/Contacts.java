package com.vishwas.bms.entity;


import com.vishwas.bms.types.ContactType;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "contact")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Contacts {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id ;

    private UUID createdBy;

    private String firstName;
    private String lastName;

    private String companyName;
    private String designation;


    @NotBlank
    @Email
    private String emailId;

    private String phoneNumber;
    private String instagramId;
    private String linkedinId;
    private String twitterId;


    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContactType type;

    private String notes;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
