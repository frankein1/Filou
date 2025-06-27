// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.time.LocalDate;
import java.util.List;

import com.docaposte.ase.csv.dto.DateRange;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DateRange(startDate = "startDate", endDate = "endDate")
public class EventsRequestDto {

    @NotNull(message = "ChildId cannot be null")
    Long childId;
    List<String> typeEvent;
    LocalDate startDate;
    LocalDate endDate;

}
