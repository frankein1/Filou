// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FilePermission {

        READ(List.of("G")),
        DELETE(List.of("D")),
        SHARE(List.of("R")),
        WRITE(List.of("CK", "NVW"));

    private final List<String> value;

}
