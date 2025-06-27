// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserPermissionDto {

    private Long idUser;
    private String firstName;
    private String lastName;
    private ProfileDto profile;
    private boolean editable;
    private List<PermissionGroupDto> permissionGroups;

}