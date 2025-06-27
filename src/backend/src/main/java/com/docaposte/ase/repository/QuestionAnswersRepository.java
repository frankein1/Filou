// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import com.docaposte.ase.entity.forms.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import com.docaposte.ase.entity.forms.AnswerForm;
import com.docaposte.ase.entity.forms.QuestionAnswers;

import java.util.List;

public interface QuestionAnswersRepository extends JpaRepository<QuestionAnswers, Long> {
    List<QuestionAnswers> findByAnswerFormId(Long answerFormId);

    void deleteByAnswerForm(AnswerForm answerForm);

    void deleteAllByQuestion(Question question);

    void deleteAllByAnswerForm(AnswerForm answerForm);
}
