// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity.forms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "question_answers")

@Builder
@AllArgsConstructor
@NoArgsConstructor

@Getter
@Setter
public class QuestionAnswers {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "qa_seq_gen")
    @SequenceGenerator(name = "qa_seq_gen", sequenceName = "question_answers_id_seq", allocationSize = 1)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_question")
    private Question question;


    @ManyToOne
    @JoinColumn(name = "id_answer")
    private Answer answer;

    @ManyToOne
    @JoinColumn(name = "id_answer_form")
    private AnswerForm answerForm;

}