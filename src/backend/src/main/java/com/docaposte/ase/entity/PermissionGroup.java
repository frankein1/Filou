// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import org.apache.commons.lang3.BooleanUtils;

import com.docaposte.ase.dto.PermissionGroupDto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
public class PermissionGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "permission_group_seq_gen")
    @SequenceGenerator(name = "permission_group_seq_gen", sequenceName = "permission_group_id_permission_group_seq", allocationSize = 1)
    @Column(name = "id_permission_group")
    private Long id;

    private String groupCode;
    private String label;
    private String navigationCode;
    private Boolean visible;
    private Integer sortOrder;

    public PermissionGroupDto toDto(){
        return PermissionGroupDto.builder()
                .groupCode(groupCode)
                .label(label)
                .id(id)
                .navigationCode(navigationCode)
                .visible(BooleanUtils.toBoolean(visible))
                .build();
    }
}
