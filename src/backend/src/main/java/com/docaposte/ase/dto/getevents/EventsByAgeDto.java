// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto.getevents;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EventsByAgeDto {

    private int year;
    private String ageString;

    private List<ProcessRespDto> details;

    public EventsByAgeDto(String ageString, int year, List<ProcessRespDto> details) {
        this.year = year;
        this.details = details;
        this.ageString = ageString;
    }
}
