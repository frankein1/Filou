// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.mappers;

import com.docaposte.ase.dto.forms.AnswerDto;
import com.docaposte.ase.dto.forms.QuestionDto;
import com.docaposte.ase.entity.forms.Answer;
import com.docaposte.ase.entity.forms.Question;

import java.util.List;

public class AnswerMapper {
    private AnswerMapper() {
        // Prevent instantiation
    }
    public static AnswerDto toDto(Answer answer, List<QuestionDto> dependentQuestions) {
        if(dependentQuestions == null) {
            return AnswerDto.builder()
                    .answerText(answer.getText())
                    .answerScore(answer.getScore())
                    .id(answer.getId())
                    .dependentQuestions(null)
                    .build();
        }
        else{
            QuestionDto[] qdto = new QuestionDto[dependentQuestions.size()];
            return AnswerDto.builder()
                    .answerText(answer.getText())
                    .answerScore(answer.getScore())
                    .id(answer.getId())
                    .dependentQuestions(dependentQuestions.toArray(qdto))
                    .build();
        }
    }

    public static Answer toEntity(AnswerDto answerDto, Question question) {
        return Answer.builder()
                .text(answerDto.getAnswerText())
                .score(answerDto.getAnswerScore())
                .question(question)
                .build();
    }
}
