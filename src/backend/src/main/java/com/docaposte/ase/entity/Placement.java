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

import java.time.Instant;
import java.time.LocalDate;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table
public class Placement {


    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "placement_seq_gen")
    @SequenceGenerator(name = "placement_seq_gen", sequenceName = "placement_id_seq", allocationSize = 100)
    @Column(name = "id", length = 100)
    private Long id;

    private String idPlacement;
    private String placementName;
    private String typeOfSupport;
    private String placementDetail;
    private String placementDescription;
    private LocalDate placementStartDate;
    private LocalDate placementEndDate;
    private Instant createdDate;
    private Instant updatedDate;
    private boolean sourceDepartment;

    @ManyToOne()
    @JoinColumn(name = "categories_id")
    private Categories categories;

    @ManyToOne()
    @JoinColumn(name = "child_id")
    private Child child;

    @ManyToOne()
    @JoinColumn(name = "id_professional")
    private Professional professional;

    @ManyToOne()
    @JoinColumn(name = "structure_id")
    private Structure structure;

    @ManyToOne
    @JoinColumn(name = "id_department")
    private Department department;

}
