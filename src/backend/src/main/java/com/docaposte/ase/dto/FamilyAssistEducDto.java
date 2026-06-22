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
public class FamilyAssistEducDto {

    private String childName;
    private String firstName;
    private String lastName;
    private Long childId;
    private String referentsName;
    private String siblingsNames;
    private List<FamilyDto> parents;
    private String parentsName;
    private boolean isCollapsed;
    private String emailUser;
    private boolean isUserExists;
    private boolean hasAcceptedTermsOfUse;
    private String age;
}
