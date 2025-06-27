// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import com.docaposte.ase.entity.Professional;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProfessionalDto {

    private Long id;
    private String externalId;
    private PersonDto person;
    private String preferredContactMode;
    private String actorType;
    private String shortDescription;
    private UserDto userDto;
    private boolean sourceDepartment;

    public Professional toEntity() {
        return Professional.builder()
                .externalId(externalId)
                .actorType(actorType)
                .shortDescription(shortDescription)
                .sourceDepartment(sourceDepartment)
                .build();
    }

}
