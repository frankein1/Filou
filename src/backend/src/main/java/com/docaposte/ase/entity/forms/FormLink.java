// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity.forms;

import com.docaposte.ase.entity.Department;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "form_link")

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class FormLink {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "form_link_id_seq")
    @SequenceGenerator(name = "form_link_id_seq", sequenceName = "form_link_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "category")
    private FormLinkCategory category;

    @Column(name = "url")
    private String url;

    @Column(name = "age")
    private int age;

    @Column(name = "title")
    private String title;

    @ManyToOne
    @JoinColumn(name = "id_department")
    private Department department;

    @Column(name = "is_generic")
    private Boolean generic;

}
