// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum EnumContactCategory {

    ADMINISTRATIVE("ADMINISTRATIVE"),
    ASE("ASE"),
    HEALTH("HEALTH"),
    SCHOOL("SCHOOLING"),
    OTHER("OTHER");

    private String type;
}
