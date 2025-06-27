// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum EnumPlacement {
    PLACEMENT("Placement"),
    HOME("Mesure à domicile");

    private String placementType;

    public static boolean contains(String type) {
        for (EnumPlacement placement : values()) {
            if (placement.placementType.equals(type)) {
                return true;
            }
        }
        return false;
    }
}
