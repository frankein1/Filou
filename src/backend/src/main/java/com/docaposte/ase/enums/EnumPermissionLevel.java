// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

import java.util.stream.Stream;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum EnumPermissionLevel {

    LOCKED(0),
    VIEW(1),
    EDIT(2),
    DELETE(1);

    private Integer level;

    public static EnumPermissionLevel fromId(Integer idLevel) {
        return Stream.of(EnumPermissionLevel.values())
                .filter(p -> p.getLevel().equals(idLevel))
                .findAny()
                .orElse(null);
    }
}
