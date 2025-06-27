// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.Collection;
import java.util.List;

import com.docaposte.ase.entity.forms.QuestionsGroup;
import com.docaposte.ase.entity.forms.ThematicSheet;
import org.springframework.data.jpa.repository.JpaRepository;

import com.docaposte.ase.entity.forms.Question;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findAllByThematicSheetId(Long formId);

    List<Question> findByQuestionsGroupId(QuestionsGroup questionsGroupId);

    List<Question> findAllByIdIn(Collection<Long> ids);

    Question getQuestionsByQuestionsGroupId(QuestionsGroup questionsGroupId);

    List<Question> findAllByQuestionsGroupId(QuestionsGroup questionsGroupId);

    void deleteAllByThematicSheet(ThematicSheet thematicSheet);
}
