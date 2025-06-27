// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DocumentGroupDto {

    private String category;
    private String permissionCode;
}
