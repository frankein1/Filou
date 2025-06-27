// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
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
public class ProfessionalStructure {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "professionalStructure_seq_gen")
    @SequenceGenerator(name = "professionalStructure_seq_gen", sequenceName = "professional_structure_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @Column(name = "structure_id", nullable = false)
    private Long structureId;

    @Column(name = "professional_id", nullable = false)
    private Long professionalId;

    @ManyToOne
    @JoinColumn(name = "professional_id", updatable = false, insertable = false)
    private Professional professional;

    private LocalDate startDate;

    private LocalDate endDate;

    private Boolean manageRight;

    public ProfessionalStructure(Long professionalId, Long structureId) {
        this.professionalId = professionalId;
        this.structureId = structureId;
    }

    @PrePersist
    protected void onCreate() {
        this.startDate = LocalDate.now();
    }

}
