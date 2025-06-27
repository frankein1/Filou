// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import jakarta.persistence.*;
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
public class MedicalProfessions {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "medical_professions_seq_gen")
    @SequenceGenerator(name = "medical_professions_seq_gen", sequenceName = "medical_professions_id_medical_professions_seq", allocationSize = 1)
    @Column(name = "id_medical_professions")
    private Long medicalProfessionsId;

    @Column(name = "name", nullable = false)
    private String name;
}
