// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class FamilyDto {
    private Long idFamily;
    private String externalId;
    private String visitationRight;
    private String housingRight;
    private String relationCode;
    private String relationDescription;
    private UserDto user;
    private LocalDate deceasedDate;
    private String deceasedDateString;
    private PersonDto person;
    private String outingRight;
    private String parentalAuthorityLabel;
    private Boolean parentalAuthority;
    private String relationShip;
    private String lastEditDate;
    private Boolean sourceDepartment;
    private String dateOfBirthWithAge;
}
