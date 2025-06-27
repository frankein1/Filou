// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class EstablishmentMembersDto {

    private String name;
    private String phone;
    private String mobile;
    private String email;
    private String fonction;

    //to avoid error when using the builder
    public EstablishmentMembersDto() {}
}
