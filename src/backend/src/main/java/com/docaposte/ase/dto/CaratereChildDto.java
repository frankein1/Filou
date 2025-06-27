// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CaratereChildDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String traitsDeCaractere;
    private String comportementAvecLesAutres;
    private String communicationAvecLesAutres;
    private String peurs;
    private String situationsProblematique;
    private String situationsApaisantes;
    private String lastEdit;

}
