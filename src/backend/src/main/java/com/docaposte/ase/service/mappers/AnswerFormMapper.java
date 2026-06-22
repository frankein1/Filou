// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.mappers;

import com.docaposte.ase.dto.forms.AnswerFormDto;
import com.docaposte.ase.dto.forms.AutonomyScoreDto;
import com.docaposte.ase.dto.forms.QuestionAnswersDto;
import com.docaposte.ase.entity.forms.AnswerForm;

import java.util.List;

public class AnswerFormMapper {
    /**
     * Return the DTO with all QA associated
     * @param answer is the AnswerForm pull from database
     * @return the DTO with all QA associated
     */

    public static AnswerFormDto toDtoWithQA(AnswerForm answer, List<QuestionAnswersDto> questionAnswersDtoList,
                                            String email, AutonomyScoreDto answerScoreInfo) {
        return toDtoWithQA(answer, questionAnswersDtoList, email, answerScoreInfo, null);
    }

    public static AnswerFormDto toDtoWithQA(AnswerForm answer, List<QuestionAnswersDto> questionAnswersDtoList,
                                            String email, AutonomyScoreDto answerScoreInfo, String senderName) {
        return AnswerFormDto.builder()
                .id(answer.getId())
                .formId(answer.getFormId())
                .startedDate(answer.getStartedDate())
                .endedDate(answer.getEndedDate())
                .sentDate(answer.getSentDate())
                .answers(questionAnswersDtoList)
                .proId(answer.getProId())
                .childId(answer.getChildId())
                .email(email)
                .autonomyScoreInfos(answerScoreInfo)
                .senderName(senderName)
                .build();
    }

    public static AnswerForm toEntity(AnswerFormDto answerDto) {
        return AnswerForm.builder()
                .id(answerDto.getId())
                .formId(answerDto.getFormId())
                .startedDate(answerDto.getStartedDate())
                .endedDate(answerDto.getEndedDate())
                .build();
    }

    /**
     * Return a AnswerFormDto without QA (avoid informations leak)
     * @param answerForm is the AnswerForm pull from database
     * @return
     */
    public static AnswerFormDto toDtoWithoutQA(AnswerForm answerForm, String motif, String email) {
        return AnswerFormDto.builder()
                .id(answerForm.getId())
                .formId(answerForm.getFormId())
                .startedDate(answerForm.getStartedDate())
                .endedDate(answerForm.getEndedDate())
                .status(answerForm.getStatus())
                .motif(motif)
                .proId(answerForm.getProId())
                .childId(answerForm.getChildId())
                .email(email)
                .build();
    }
}
