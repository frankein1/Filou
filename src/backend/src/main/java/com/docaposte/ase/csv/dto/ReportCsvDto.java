// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReportCsvDto {

    private String message;

    @JsonProperty("nb_elements_created")
    private int nbElementsCreated;

    @JsonProperty("nb_elements_updated")
    private int nbElementsUpdated;

    private List<ErrorLineCsvDto> errors;

    private String file;

    public boolean containsErrors() {
        return !errors.isEmpty();
    }
}
