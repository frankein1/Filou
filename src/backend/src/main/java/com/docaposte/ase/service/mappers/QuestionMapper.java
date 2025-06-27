// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.mappers;

import com.docaposte.ase.entity.forms.QuestionType;
import com.docaposte.ase.dto.forms.QuestionDto;
import com.docaposte.ase.entity.forms.Question;
import com.docaposte.ase.entity.forms.ThematicSheet;

public class QuestionMapper {

    private QuestionMapper() {
        // Private constructor to prevent instantiation
    }

    public static QuestionDto toDTO(Question question) {
        return QuestionDto.builder()
                .id(question.getId())
                .question(question.getQuestionName())
                .questionType(question.getQuestionType().toString())
                .isSubQuestion(question.getQuestionsGroupId() != null)
                .build();
    }

    public static Question toEntity(QuestionDto questionDTO, ThematicSheet thematicSheet) {
        QuestionType type = QuestionType.valueOf(questionDTO.getQuestionType());
        return Question.builder()
                .questionName(questionDTO.getQuestion())
                .questionType(type)
                .thematicSheet(thematicSheet)
                .id(questionDTO.getId())
                .build();
    }
}
