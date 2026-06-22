// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto.forms;

import java.time.Instant;
import java.util.List;

import com.docaposte.ase.enums.AnswerFormStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Builder
@AllArgsConstructor
@NoArgsConstructor

@Getter
@Setter
public class AnswerFormDto {
    private Long id;
    private Long formId;
    private Instant startedDate;
    private Instant endedDate;
    private AnswerFormStatus status;
    private List<QuestionAnswersDto> answers;
    private AutonomyScoreDto autonomyScoreInfos;
    private String motif;
    private Long proId;
    private Long childId;
    private String email;
    private Instant sentDate;
    private String senderName;
}
