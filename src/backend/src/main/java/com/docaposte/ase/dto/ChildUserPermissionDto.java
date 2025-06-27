// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class ChildUserPermissionDto {

    private ChildDto child;
    private List<UserPermissionDto> userPermissions;
    private ProfileDto profile;

}
