// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class DeleteGroupDto {

    @NotEmpty
    private String name;
}
