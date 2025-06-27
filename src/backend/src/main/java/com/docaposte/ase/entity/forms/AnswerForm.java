// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity.forms;

import java.time.Instant;

import com.docaposte.ase.enums.AnswerFormStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "answer_form")

@Builder
@AllArgsConstructor
@NoArgsConstructor

@Getter
@Setter
public class AnswerForm {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "answerform_seq_gen")
    @SequenceGenerator(name = "answerform_seq_gen", sequenceName = "answer_form_id_seq", allocationSize = 1)
    private Long id;

    @Column(name = "id_form")
    private Long formId;

    @Column(name = "child_id")
    private Long childId;

    @Column(name = "pro_id")
    private Long proId;

    @Column(name = "started_date")
    private Instant startedDate;

    @Column(name = "ended_date")
    private Instant endedDate;

    @Column(name = "sent_date")
    private Instant sentDate;

    @Column(name = "answer_status")
    @Enumerated(EnumType.STRING)
    private AnswerFormStatus status;

    public AnswerForm(Long formId, Long childId, Instant timestamp, AnswerFormStatus status) {
        this.formId = formId;
        this.childId = childId;
        this.sentDate = timestamp;
        this.status = status;
    }
}
