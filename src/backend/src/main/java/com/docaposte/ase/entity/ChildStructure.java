// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.Instant;
import java.util.Date;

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
public class ChildStructure {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "childStructure_seq_gen")
    @SequenceGenerator(name = "childStructure_seq_gen", sequenceName = "child_structure_id_child_structure_seq", allocationSize = 1)
    @Column(name = "id_child_structure")
    private Long id;

    @Column(name = "id_child", nullable = false)
    private Long childId;

    @ManyToOne
    @JoinColumn(name = "id_child", updatable = false, insertable = false)
    private Child child;

    @ManyToOne
    @JoinColumn(name = "id_structure", updatable = false, insertable = false)
    private Structure structure;

    @Column(name = "id_structure", nullable = false)
    private Long structureId;

    private Instant createdDate;

    private boolean sourceDepartment;

    public ChildStructure(Long childId, Long familyId) {
        this.childId = childId;
        this.structureId = familyId;
    }

    public void updateFromCsv() {
        this.setSourceDepartment(true);
        this.setCreatedDate(Instant.now());
    }

    public ChildMappingDto toChildMapping() {
        return  ChildMappingDto.builder()
                .actorExternalId(structure.getExternalId())
                .childExternalId(child.getExternalId())
                .type(EnumCsvMappingType.STRUCTURE)
                .build();
    }

}
