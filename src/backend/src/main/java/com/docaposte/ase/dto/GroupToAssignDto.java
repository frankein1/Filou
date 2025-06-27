// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class GroupToAssignDto {

    @NotEmpty
    private String groupFolder;
    @NotEmpty
    private String groupUser;
    @NotEmpty
    private String privileges;
    private boolean skipAlreadyExists;
}
