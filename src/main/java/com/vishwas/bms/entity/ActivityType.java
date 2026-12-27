package com.vishwas.bms.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "activity_types",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_activity_type_name",
                        columnNames = {"name"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_activity_type_name",
                        columnList = "name"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@AttributeOverride(
        name = "name",
        column = @Column(name = "name", nullable = false, length = 255)
)
public class ActivityType extends AbstractEntity {

    @Column(length = 50)
    private String icon;

    @Column(length = 30)
    private String color;

    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;
}