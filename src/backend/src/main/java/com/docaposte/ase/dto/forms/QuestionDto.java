// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto.forms;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class QuestionDto {
    private String question;
    private String questionType;
    private Long id;
    private List<AnswerDto> answers;
    private Boolean mandatory;
    private Boolean isSubQuestion;
}
