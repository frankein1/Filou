// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IdentityDataDto {
    private Long childId;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String dateOfBirthFormatted;
    private String placeOfBirth;
    private String phone;
    private String email;
    private List<FamilyDto> families;
    private String department;
    private String age;

}
