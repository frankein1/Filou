// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.util.List;

import lombok.Data;

@Data
public class ChildUserPermissionResponse {

    List<ChildUserPermissionDto> childUserPermissions;
    List<PermissionGroupDto> permissionGroups;
}
