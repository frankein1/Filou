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
public class HealthDataDto {

    private List<String> allergies;
    private List<String> appareillages;
    private List<String> operations;
    private String  mdphNotification;
    private String  referent;
    private List<MedicalFollowUpsDto> medicalFollowUps;
    private PrimaryDoctorDto primaryDoctor;
    private String lastEdit;

}
