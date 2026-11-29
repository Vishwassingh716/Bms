package com.vishwas.bms.entity;


import com.vishwas.bms.types.LeadAccessLevel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "lead_access_grants",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_lead_access_grant_owner_employee",
                        columnNames = {"owner_id", "employee_id"}
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadAccessGrant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @Column(name = "employee_id", nullable = false)
    private UUID givenToEmployeeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_level", nullable = false)
    private LeadAccessLevel accessLevel;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
