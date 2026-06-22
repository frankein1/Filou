// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfficerDirectionDeptDto {

    private String childName;
    private String firstName;
    private String lastName;
    private Long childId;
    private List<ChildPlacementDto> placement;
    private List<FamilyDto> parents;
    private String referentsName;
    private String city;
    private String siblingsNumber;
    private boolean isUserExists;
    private boolean hasAcceptedTermsOfUse;
    private String age;
    private String actorType;
}
