// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import com.docaposte.ase.enums.EnumCsvMappingType;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChildMappingDto {

    private String childExternalId;
    private String actorExternalId;
    private EnumCsvMappingType type;
}
