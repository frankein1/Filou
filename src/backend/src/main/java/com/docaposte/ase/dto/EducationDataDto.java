// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class EducationDataDto {

    private String course;
    private List<String> options;
    private List<String> cafeteriaDays;
    private List<String> attendanceDays;
    private String etablissement;
    private String anneeScolaire;
    private String address;
    private String phone;
    private String linkPronote;
    private List<EstablishmentMembersDto> members;
    private String lastEdit;

    //to avoid error when using the builder
    public EducationDataDto() {}

}
