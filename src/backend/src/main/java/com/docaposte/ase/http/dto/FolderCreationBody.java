// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.http.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FolderCreationBody {

    @JsonProperty("dossier_parent_id")
    private Long parentFolderId;

    @JsonProperty("beneficiaire_id")
    private Long beneficiaireId;

    @JsonProperty("b_prive")
    private Boolean bPrive;

    private String nom;

    public FolderCreationBody(Long beneficiaireId, Boolean bPrive, String nom) {
        this.beneficiaireId = beneficiaireId;
        this.bPrive = bPrive;
        this.nom = nom;
    }

    public FolderCreationBody(Long parentFolderId, Long beneficiaireId, Boolean bPrive, String nom) {
        this.parentFolderId = parentFolderId;
        this.beneficiaireId = beneficiaireId;
        this.bPrive = bPrive;
        this.nom = nom;
    }



}
