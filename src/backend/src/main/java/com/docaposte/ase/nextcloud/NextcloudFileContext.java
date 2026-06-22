// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.nextcloud;

import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.enums.EnumPermissionLevel;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class NextcloudFileContext extends NextcloudChildContext{

    EnumPermissionLevel permissionLevel;

    public NextcloudFileContext(ChildDto child) {
        super(child);
    }

    public NextcloudFileContext(UserDto user, ChildDto child, EnumPermissionLevel permissionLevel) {
        super(user, child, null);
        this.permissionLevel = permissionLevel;
    }

}
