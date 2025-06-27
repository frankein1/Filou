// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto.getevents;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcessRespDto {

    private String typeEvent;
    private String uniqueId;

    private LocalDate startDate;
    private LocalDate endDate;
    private String category;
    private String comment;
    private String link;
    private boolean isRequired;

    private String typeOfSupport;

    private String course;
    private String establishment;
    private String schoolYear;

    private Long eventId;
    private String eventName;
    private String place;

    private String dateMessage;

    private String detailEvent;
    private String descriptionEvent;

    private boolean isDeletable;
}
