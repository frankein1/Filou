// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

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
public class ProfilePermission {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ProfilePermissionSeqGen")
    @SequenceGenerator(name = "ProfilePermissionSeqGen", sequenceName = "profile_permission_id_profile_permission_seq", allocationSize = 1)
    @Column(name = "id_profile_permission")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_profile")
    private Profile profile;

    @ManyToOne
    @JoinColumn(name = "id_permission")
    private Permission permission;

    @ManyToOne
    @JoinColumn(name = "id_department")
    private Department department;


}
