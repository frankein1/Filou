// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import com.docaposte.ase.enums.PermissionOverrideType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
public class PermissionUserOverride {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "permission_override_seq_gen")
    @SequenceGenerator(name = "permission_override_seq_gen", sequenceName = "permission_user_override_id_permission_override_seq", allocationSize = 1)
    @Column(name = "id_permission_override")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_user")
    private User user;

    @ManyToOne
    @JoinColumn(name = "id_permission")
    private Permission permission;

    @ManyToOne
    @JoinColumn(name = "id_child")
    private Child child;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PermissionOverrideType overrideType;

}
