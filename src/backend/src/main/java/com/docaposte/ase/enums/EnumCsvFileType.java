// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum EnumCsvFileType {

    CHILDREN("enfants"),
    FAMILY("familles"),
    PROFESSIONAL("professionnels"),
    MAPPING("mapping"),
    STRUCTURE("structures"),
    EVENT("evenements");

    private String filePrefix;

}
