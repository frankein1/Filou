// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity.forms;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "form_link_category")

@Builder
@AllArgsConstructor
@NoArgsConstructor

@Getter
@Setter
public class FormLinkCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "form_link_category_id_seq")
    @SequenceGenerator(name = "form_link_category_id_seq", sequenceName = "form_link_category_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @Column(name = "category_code")
    private String categoryCode;

    @Column(name = "category")
    private String frCategory;

    @Column(name = "label")
    private String frLabel;
}
