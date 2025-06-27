// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto.forms;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
public class ChildrenFormDto {

    private Long childId;
    private String childName;
    private String formName;
    private Long formId;
    private Long answerFormId;
    private Instant sentDate;
    private String status;
    private Instant startedDate;
    private Instant endedDate;
    private String childAge;
}
