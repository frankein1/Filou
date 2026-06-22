// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import com.docaposte.ase.enums.EnumProfile;

import com.docaposte.ase.enums.EnumProfileType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProfileDto {

    private EnumProfile code;
    private String label;
    private EnumProfileType type;
    private String profileCsvColumn;
    private boolean visible;

}
