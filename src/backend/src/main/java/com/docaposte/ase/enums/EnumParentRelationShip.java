// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum EnumParentRelationShip {

    PARENT("PARENT","1"),
    BROTHER("FRERE","2"),
    SISTER("SOEUR","3");

    private String relationName;
    private String relationCode;
}
