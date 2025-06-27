// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import com.docaposte.ase.dto.DepartmentDto;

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
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "department_seq_gen")
    @SequenceGenerator(name = "department_seq_gen", sequenceName = "department_id_department_seq", allocationSize = 1)
    @Column(name = "id_department")
    private Long id;

    private String code;
    private String name;
    private String keycloakClientId;
    private Long permissionDepartementId;
    private Boolean enabled;

    public DepartmentDto toDto() {
        return DepartmentDto.builder()
                .code(code)
                .name(name)
                .enabled(enabled)
                .permissionDepartementId(permissionDepartementId)
                .id(id)
                .build();
    }
}
