// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum EnumProfile {

    REFERENT(1),
    FAMILY_ASSISTANT(2),
    OFFICER(3),
    DEPARTMENT_MANAGER(4),
    ADMINISTRATIVE_MANAGER(5),
    EDUCATOR(6),
    YOUNG(7),
    YOUNG_TEENAGER(18),
    YOUNG_ADULT(8),
    SUPERVISOR(9),
    FAMILY(10),
    STRUCTURE_MANAGER(11),
    TRUSTED_THIRD_PARTY(12),
    REGIONAL_MANAGER(13),
    UNIT_MANAGER(14),
    ASSISTANT_REGIONAL_MANAGER(15),
    COORDINATOR(16),
    HEALTH(17),
    ADMIN(-1);

    private Integer id;

    public static EnumProfile fromId(Integer id) {
        for (EnumProfile profile : values()) {
            if (profile.id.equals(id)) {
                return profile;
            }
        }
        return null;
    }
}
