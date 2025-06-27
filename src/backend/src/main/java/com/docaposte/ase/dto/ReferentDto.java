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
public class ReferentDto {

    private String childName;
    private Long childId;
    private List<ChildPlacementDto> childPlacement;
    private String parentsName;
    private String siblingsName;
    private boolean isCollapsed;
    private boolean isUserExists;
    private String emailUser;
    private String age;
}
