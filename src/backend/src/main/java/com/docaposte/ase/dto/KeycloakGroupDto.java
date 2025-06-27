// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class KeycloakGroupDto {

    @NonNull
    String name;
    String path;
    String departmentCode;
    String keycloakId;
    List<KeycloakGroupDto> subGroups = new ArrayList<KeycloakGroupDto>();
    Set<String> permissions;

}
