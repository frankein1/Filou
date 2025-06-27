// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.Instant;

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
public class ChildProfessional {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "childProfessional_seq_gen")
    @SequenceGenerator(name = "childProfessional_seq_gen", sequenceName = "child_professional_id_child_professional_seq", allocationSize = 1)
    @Column(name = "id_child_professional")
    private Long id;

    @Column(name = "id_child", nullable = false)
    private Long childId;

    @Column(name = "id_professional", nullable = false)
    private Long professionalId;

    @ManyToOne
    @JoinColumn(name = "id_child", updatable = false, insertable = false)
    private Child child;

    @ManyToOne
    @JoinColumn(name = "id_professional", updatable = false, insertable = false)
    private Professional professional;

    private Instant createdDate;
    private boolean sourceDepartment;

    public ChildProfessional(Long childId, Long professionalId, Boolean sourceDepartment) {
        this.childId = childId;
        this.professionalId = professionalId;
        this.sourceDepartment = sourceDepartment;
        this.createdDate = Instant.now();
    }

    public ChildMappingDto toChildMapping() {
        return  ChildMappingDto.builder()
                .actorExternalId(professional.getExternalId())
                .childExternalId(child.getExternalId())
                .type(EnumCsvMappingType.PROFESSIONAL)
                .build();
    }

}
