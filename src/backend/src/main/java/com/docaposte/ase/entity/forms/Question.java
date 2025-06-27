// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity.forms;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "question")

@Builder
@AllArgsConstructor
@NoArgsConstructor

@Getter
@Setter
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "question_seq_gen")
    @SequenceGenerator(name = "question_seq_gen", sequenceName = "question_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @Column(name = "question")
    private String questionName;

    @Enumerated(EnumType.STRING)
    private QuestionType questionType;

    @ManyToOne
    @JoinColumn(name = "thematic_sheet_id")
    private ThematicSheet thematicSheet;

    @ManyToOne
    @JoinColumn(name = "question_group_id")
    private QuestionsGroup questionsGroupId;

    @Column(name = "external_id")
    private Long externalId;

}
