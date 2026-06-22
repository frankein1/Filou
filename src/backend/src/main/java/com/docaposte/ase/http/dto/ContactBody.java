// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.http.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContactBody {
    private String prenom;
    private String telephone;
    private String email;
    private String commentaire;
    private String association;
    private String beneficiaire;

    @JsonProperty("b_prive")
    private boolean bPrive;

    private String nom;

    @JsonProperty("beneficiaire_id")
    private Long beneficiaireId;
}
