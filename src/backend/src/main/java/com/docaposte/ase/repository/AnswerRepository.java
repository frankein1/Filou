// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import com.docaposte.ase.entity.forms.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import com.docaposte.ase.entity.forms.Answer;

import java.util.Collection;
import java.util.List;

public interface AnswerRepository extends JpaRepository<Answer, Long> {

    List<Answer> findAllByQuestionId(Long id);

    List<Answer> findAllByExternalId(Long externalId);

    List<Answer> findAllByIdIn(Collection<Long> ids);

    void deleteAllByQuestion(Question question);
}
