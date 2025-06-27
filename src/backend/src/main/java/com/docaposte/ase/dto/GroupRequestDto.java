// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@Builder
@ToString
@AllArgsConstructor
public class GroupRequestDto {

    @NotEmpty
    private String id;
    @NotEmpty
    private String familyName;
    @NotEmpty
    private String firstName;
    @NotEmpty
    private String dateOfBirth;
    @NotEmpty
    private String departmentCode;
    private boolean skipAlreadyExists;
}
