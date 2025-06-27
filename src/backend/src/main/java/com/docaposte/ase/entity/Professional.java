// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.Instant;

import com.docaposte.ase.csv.dto.ProfessionalCsvDto;
import com.docaposte.ase.dto.ProfessionalDto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Table
public class Professional extends BasePersonEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "professional_seq_gen")
    @SequenceGenerator(name = "professional_seq_gen", sequenceName = "professional_id_professional_seq", allocationSize = 1)
    @Column(name = "id_professional")
    private Long id;

    @Column(updatable = false)
    private String externalId;

    @OneToOne()
    @JoinColumn(name = "id_user", updatable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "id_department", nullable = false)
    private Department department;

    private String actorType;

    private String shortDescription;

    @Column(updatable = false)
    private Instant createdDate;

    private Instant updatedDate;

    private boolean sourceDepartment;

    private Boolean needNextcloudUpdate;

    private String groupeVie;

    @PrePersist
    protected void onCreate() {
        this.createdDate = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedDate = Instant.now();
    }

    public void updateFromCsv(ProfessionalCsvDto proCsv) {
        this.setActorType(proCsv.getActorType());
        this.setShortDescription(proCsv.getShortDescription());
        this.setSourceDepartment(true);
    }

    public ProfessionalDto  toProfessionalDto() {
        return ProfessionalDto.builder()
        .id(id)
        .sourceDepartment(sourceDepartment)
        .person(person != null ? person.toDto() : null)
        .actorType(actorType)
        .shortDescription(shortDescription)
        .externalId(externalId)
        .userDto(user != null ? user.toDto() : null)
        .build();
    }

}
