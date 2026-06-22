// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.Instant;

import com.docaposte.ase.csv.dto.MappingCsvDto;
import com.docaposte.ase.dto.ChildMappingDto;
import com.docaposte.ase.enums.EnumCsvMappingType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table
public class ChildFamily {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "childFamily_seq_gen")
    @SequenceGenerator(name = "childFamily_seq_gen", sequenceName = "child_family_id_child_family_seq", allocationSize = 1)
    @Column(name = "id_child_family")
    private Long id;

    @Column(name = "id_child", nullable = false)
    private Long childId;

    @Column(name = "id_family", nullable = false)
    private Long familyId;

    @ManyToOne
    @JoinColumn(name = "id_child", updatable = false, insertable = false)
    private Child child;

    @ManyToOne
    @JoinColumn(name = "id_family", updatable = false, insertable = false)
    private Family family;

    private Boolean parentalAuthority;

    private String visitationRight;

    private Boolean housingRight;

    private Boolean outingRight;

    private String visitationFrequency;

    private String housingFrequency;

    private String outingFrequency;

    public ChildFamily(Long childId, Long familyId, Boolean parentalAuthority) {
        this.childId = childId;
        this.familyId = familyId;
        this.parentalAuthority = parentalAuthority;
    }

    public ChildFamily(Long childId, Long familyId) {
        this.childId = childId;
        this.familyId = familyId;

    }

    private Instant createdDate;
    private boolean sourceDepartment;

    public void createFromCsv(MappingCsvDto mappingCsvDto) {
        this.setSourceDepartment(true);
        this.setCreatedDate(Instant.now());
        updateFromCsv(mappingCsvDto);
    }

    public void updateFromCsv(MappingCsvDto mappingCsvDto) {
        this.setParentalAuthority(mappingCsvDto.getParentalAuthority() != null && mappingCsvDto.getParentalAuthority());
        this.setVisitationRight(mappingCsvDto.getVisitationRight() != null ? mappingCsvDto.getVisitationRight() : "Non renseigné");
        this.setHousingRight(mappingCsvDto.getHousingRight() != null && mappingCsvDto.getHousingRight());
        this.setOutingRight(mappingCsvDto.getOutingRight());
        this.setVisitationFrequency(mappingCsvDto.getVisitationFrequency());
        this.setHousingFrequency(mappingCsvDto.getHousingFrequency());
        this.setOutingFrequency(mappingCsvDto.getOutingFrequency());
    }

    public ChildMappingDto toChildMapping() {
        return  ChildMappingDto.builder()
                .actorExternalId(family.getExternalId())
                .childExternalId(child.getExternalId())
                .type(EnumCsvMappingType.FAMILY)
                .build();
    }
}
