// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import com.docaposte.ase.entity.forms.AnswerForm;
import com.docaposte.ase.entity.forms.Commentary;
import com.docaposte.ase.entity.forms.ThematicSheet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentaryRepository extends JpaRepository<Commentary, Long> {
    List<Commentary> getCommentariesByThematicSheetAndAnswerForm(ThematicSheet thematicSheet, AnswerForm answerForm);

    List<Commentary> getCommentariesByAnswerForm(AnswerForm answerForm);

    void deleteByAnswerForm(AnswerForm answerForm);

    void deleteAllByAnswerForm(AnswerForm answerForm);
}
