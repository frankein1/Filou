// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CenterOfInterestDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String couleurPreferee;
    private String animalPrefere;
    private List<String> ceQuilAdoreManger;
    private List<String> ceQuilNaimePasManger;
    private List<String> musiquesOuArtistesPreferes;
    private List<String> seriesOuFilmsPreferes;
    private List<String> livresOuBandesDessineesPreferes;
    private List<String> passeTemps;
    private String lastEdit;

}
