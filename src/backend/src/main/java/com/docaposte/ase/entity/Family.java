// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.Instant;
import java.time.LocalDate;

import com.docaposte.ase.csv.dto.FamilyCsvDto;
import com.docaposte.ase.dto.FamilyDto;
import com.docaposte.ase.util.DateUtils;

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
public class Family extends BasePersonEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "family_seq_gen")
    @SequenceGenerator(name = "family_seq_gen", sequenceName = "family_id_family_seq", allocationSize = 1)
    @Column(name = "id_family", length = 100)
    private Long familyId;

    @OneToOne()
    @JoinColumn(name = "id_user")
    private User user;

    @ManyToOne()
    @JoinColumn(name = "id_relation")
    private Relationship relationship;

    @ManyToOne
    @JoinColumn(name = "id_department", nullable = false, updatable = false)
    private Department department;

    @Column(updatable = false)
    private String externalId;

    private String relationDescription;

    @Column(updatable = false)
    private Instant createdDate;

    private Instant updatedDate;

    private LocalDate deceasedDate;

    private boolean sourceDepartment;

    private boolean needNextcloudUpdate;

    @PrePersist
    protected void onCreate() {
        this.createdDate = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedDate = Instant.now();
    }

    public void updateFromCsv(FamilyCsvDto familyCsv) {
        this.setRelationDescription(familyCsv.getRelationDescription());
        this.setSourceDepartment(true);
        this.setNeedNextcloudUpdate(true);
        this.setDeceasedDate(familyCsv.getDeceasedDate());
    }

    public FamilyDto toFamilyDto() {
        return FamilyDto.builder()
                .idFamily(familyId)
                .externalId(externalId)
                .person(person != null ? person.toDto() : null)
                .user(user == null ? null : user.toDto())
                .relationCode(relationship != null ? relationship.getRelationCode() : null)
                .relationShip(relationship != null ? relationship.getRelationshipLabel() : null)
                .relationDescription(relationDescription)
                .deceasedDate(deceasedDate)
                .deceasedDateString(deceasedDate != null ? deceasedDate.format(DateUtils.DATE_FORMATTER) : "")
                .build();
    }
}
