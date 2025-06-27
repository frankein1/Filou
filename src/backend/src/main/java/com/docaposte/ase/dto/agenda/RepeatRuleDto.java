// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto.agenda;

import lombok.*;

@Getter
@Setter
@Builder
public class RepeatRuleDto {
    private String frequency;
    private Integer interval;
    private DateDto startDate;
    private DateDto endDate;
    private String[] byDay;
    private String[] byMonthDay;
    private String[] byMonth;
}

