// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import com.docaposte.ase.dto.EventCategoryDto;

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
public class Categories {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "categories_seq_gen")
    @SequenceGenerator(name = "categories_seq_gen", sequenceName = "categories_id_seq", allocationSize = 1)
    @Column(name = "id", length = 100)
    private Long id;

    private Long categoriesId;
    private String categoriesLabel;
    private String categoriesType;

    public EventCategoryDto toDto() {
        return EventCategoryDto.builder()
                .label(categoriesLabel)
                .type(categoriesType)
                .id(id)
                .build();
    }
}
