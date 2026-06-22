// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import com.docaposte.ase.enums.EnumStructureType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StructureDto {

    private Long id;
    private String name;
    private String city;
    private Long parentStructureId;
    private EnumStructureType type;
    private List<StructureDto> unitList;
    private Boolean manageRight;

    @JsonIgnore
    public boolean isStructure() {
        return type == EnumStructureType.STRUCTURE || type == EnumStructureType.STRUCTURE_UNIT;
    }
}
