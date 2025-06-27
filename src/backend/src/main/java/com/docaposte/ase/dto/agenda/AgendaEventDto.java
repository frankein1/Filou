// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto.agenda;

import com.docaposte.ase.enums.AgendaCategory;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AgendaEventDto {
    private String eventName;
    private String eventDescription;
    private DateDto eventStartDate;
    private DateDto eventEndDate;
    private String eventLocation;
    private List<AttendeeDto> eventAttendees;
    private Boolean eventAllDay;
    private List<AgendaCategory> eventCategories;
    private String eventRepeatRules;
    private String eventRepeatRuleShowable;
    private String eventUID;
    private String eventUrl;
}