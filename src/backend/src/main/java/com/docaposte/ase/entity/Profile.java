// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import org.apache.commons.lang3.EnumUtils;

import com.docaposte.ase.dto.ProfileDto;
import com.docaposte.ase.enums.EnumProfile;
import com.docaposte.ase.enums.EnumProfileType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
public class Profile {


    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "profile_seq_gen")
    @SequenceGenerator(name = "profile_seq_gen", sequenceName = "profile_id_profile_seq", allocationSize = 1)
    @Column(name = "id_profile", length = 100)
    private Long id;

    @Column(name = "profile_id_ext")
    private Integer profileIdExt;
    private String profileLabel;
    private String profileCsvColumn;
    @Column
    private String profileCode;
    private String childrenDisplayType;
    @Column
    private Integer sortOrder;
    @Column
    @Enumerated(EnumType.STRING)
    private EnumProfileType profileType;

    public ProfileDto toDto() {
        return ProfileDto.builder()
                .code(EnumProfile.valueOf(profileCode))
                .label(profileLabel)
                .type(profileType)
                .profileCsvColumn(profileCsvColumn)
                .build();
    }

    public boolean isProfessional() {
        return profileType == EnumProfileType.PROFESSIONAL;
    }

    public boolean isAdmin() {
        return EnumProfile.ADMIN == EnumUtils.getEnum(EnumProfile.class, profileCode);
    }
}
