package com.vishwas.bms.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;


@Entity
@Getter
@Setter
@SuperBuilder
public class Leads extends AbstractEntity{


    @Column(name = "phone_number")
    private String  phoneNumber;
}
