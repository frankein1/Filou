// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import com.docaposte.ase.dto.PermissionDto;
import com.docaposte.ase.dto.ProfileDto;
import com.docaposte.ase.enums.EnumProfile;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "permission_seq_gen")
    @SequenceGenerator(name = "permission_seq_gen", sequenceName = "permission_id_permission_seq", allocationSize = 1)
    @Column(name = "id_permission")
    private Long id;

    private String codePermission;
    private String typePermission;
    private Integer levelPermission;
    private Integer sortOrder;

    private Boolean display;

    @ManyToOne
    @JoinColumn(name = "id_permission_group")
    private PermissionGroup group;


    public PermissionDto toDto() {
        return PermissionDto.builder()
                .code(codePermission)
                .level(levelPermission)
                .build();
    }

}
