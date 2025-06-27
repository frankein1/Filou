// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChildProfileDto {

    private IdentityDataDto identity;
    private HealthDataDto health;
    private List<EducationDataDto> educations;
    private List<HobbiesDataDto> hobbies;
    private PortraitDataDto portrait;
    private SchoolClassesDto schoolClasses;
    private SchoolProfessionsDto schoolProfessions;
    private String lastEditEducations;
    private String lastEditHobbies;
}
