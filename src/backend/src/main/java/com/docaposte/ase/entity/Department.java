// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.util.List;

import com.docaposte.ase.dto.DepartmentDto;

import com.docaposte.ase.enums.EnumStructureType;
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
    private Long vaultQuotaSize;
    private List<String> emailAllowList;
    private Boolean notificationEnabled;
    @Enumerated(EnumType.STRING)
    private EnumStructureType  structureType;
    private Integer autonomyMinimumAge;

    public DepartmentDto toDto() {
        return DepartmentDto.builder()
                .code(code)
                .name(name)
                .enabled(enabled)
                .permissionDepartmentId(permissionDepartementId)
                .emailAllowList(emailAllowList)
                .autonomyMinimumAge(autonomyMinimumAge)
                .id(id)
                .build();
    }
}
