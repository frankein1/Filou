// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity.forms;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "commentary")

@Builder
@AllArgsConstructor
@NoArgsConstructor

@Getter
@Setter
public class Commentary {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "commentary_id_seq")
    @SequenceGenerator(initialValue = 1,allocationSize = 1,name = "commentary_id_seq",sequenceName = "commentary_id_seq")
    @Column(name = "id")
    private Long id;

    @Column(name = "commentary")
    private String comment;

    @OneToOne
    @JoinColumn(name = "thematic_sheet_id", referencedColumnName = "id")
    private ThematicSheet thematicSheet;

    @OneToOne
    @JoinColumn(name = "answer_form_id", referencedColumnName = "id")
    private AnswerForm answerForm;

    @Column(name = "type")
    private CommentaryType commentaryType;

}
