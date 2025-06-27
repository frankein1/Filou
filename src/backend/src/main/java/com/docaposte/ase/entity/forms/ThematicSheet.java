// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity.forms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "thematic_sheet")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ThematicSheet {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ts_seq_gen")
    @SequenceGenerator(name = "ts_seq_gen", sequenceName = "thematic_sheet_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @Column(name = "title")
    private String title;

    @Column(name = "id_department")
    private Long departmentId;

    @Column(name = "external_id")
    private Long externalId;

}