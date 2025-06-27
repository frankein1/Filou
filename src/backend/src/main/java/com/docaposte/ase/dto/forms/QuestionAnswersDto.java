// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto.forms;

import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor

@Getter
@Setter
public class QuestionAnswersDto {
    private Long questionId;
    private Long[] answersId;
    private String answerText;
}
