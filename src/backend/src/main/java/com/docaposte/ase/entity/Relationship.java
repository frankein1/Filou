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
public class Relationship {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "relationship_seq_gen")
    @SequenceGenerator(name = "relationship_seq_gen", sequenceName = "relationship_id_relationship_seq", allocationSize = 1)
    @Column(name = "id_relationship", length = 100)
    private Long relationShipId;

    private String relationCode;
    private String relationshipLabel;

}
