package com.vishwas.bms.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
public class Pipeline extends AbstractEntity{

    @Column(nullable = false)
    private UUID ownerId;
    private String ownerName;
    private String ownerRole;

    private UUID organizationId;
    private String organizationName;

}
