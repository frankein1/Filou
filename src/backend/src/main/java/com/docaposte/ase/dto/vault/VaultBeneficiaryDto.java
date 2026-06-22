// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto.vault;

import java.time.OffsetDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class VaultBeneficiaryDto {

    @JsonProperty("@context")
    private String context;

    @JsonProperty("@id")
    private String idUrl;

    @JsonProperty("@type")
    private String type;

    @JsonProperty("id")
    private Long id;

    @JsonProperty("total_file_size")
    private Long totalFileSize;

    @JsonProperty("date_naissance")
    private OffsetDateTime dateNaissance;

    @JsonProperty("user")
    private VaultUserDto user;

    @JsonProperty("centres")
    private List<Object> centres; // À remplacer par List<CentreDto> si la structure est connue

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;

    @JsonProperty("updated_at")
    private OffsetDateTime updatedAt;

    @JsonProperty("distant_id")
    private String distantId;
}