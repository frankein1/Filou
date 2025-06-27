// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.util;

import java.util.List;

import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.enums.EnumPermission;

public class PermissionUtils {

    public static boolean hasPermission(UserDto userDto, EnumPermission permission) {
        return hasAnyPermissions(userDto, List.of(permission));
    }

    public static boolean hasAnyPermissions(UserDto userDto, List<EnumPermission> permissions) {
        return permissions.stream()
                .map(EnumPermission::name)
                .anyMatch(userDto.getPermissions()::contains);
    }

}
