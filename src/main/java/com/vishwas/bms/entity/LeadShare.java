package com.vishwas.bms.entity;

import com.vishwas.bms.types.LeadAccessLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "lead_shares",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"lead_id", "employee_id"}
                )
        }
)
@Getter
@Setter
public class LeadShare {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;


    @Column(name = "lead_id", nullable = false)
    private UUID lead;


    @Column(name = "employee_id", nullable = false)
    private UUID employee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LeadAccessLevel accessLevel;


    @Column(name = "shared_by", nullable = false)
    private UUID sharedBy;


    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
