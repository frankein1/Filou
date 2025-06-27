// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

import java.util.stream.Stream;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EnumCsvMappingType {

    FAMILY("PROCHE"),
    PROFESSIONAL("PRO"),
    STRUCTURE("STRUCTURE");

    private String value;

    public static EnumCsvMappingType fromValue(String value) {
        return Stream.of(values())
                .filter(type -> type.value.equals(value))
                .findFirst()
                .orElse(null);
    }
}
