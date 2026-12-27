package com.vishwas.bms.entity;


import jakarta.persistence.Entity;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.UUID;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
public class Organization extends AbstractEntity {

    private String phoneNumber;

    @Email
    private String emailId;

    private String address;

    private String categoryName;

}
