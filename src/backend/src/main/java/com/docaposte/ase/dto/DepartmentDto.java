// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class DepartmentDto {

    private Long id;
    private String code;
    private String name;
    private Boolean enabled;
    private Long permissionDepartmentId;
    private List<String> emailAllowList;
    private Integer autonomyMinimumAge;

}
