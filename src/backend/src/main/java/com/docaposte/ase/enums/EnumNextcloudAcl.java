// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum EnumNextcloudAcl {

    NO_RIGHT("---", "0", "31"),
    READ_ONLY("---", "1", "31"),
    WRITE("w--", "7", "31"),
    SHARE("-s-", "17", "31"),
    DELETE("--d", "9", "31"),
    WRITE_SHARE("ws-", "23", "31"),
    WRITE_DELETE("w-d", "15", "31"),
    SHARE_DELETE("-sd", "25", "31"),
    ALL_PRIVILEGES("wsd", "31", "31");

    private final String code;
    private final String value;
    private final String maskValue;

    public static EnumNextcloudAcl fromCode(String code) {
        for (EnumNextcloudAcl permission : values()) {
            if (permission.code.equals(code)) {
                return permission;
            }
        }
        return null;
    }
}
