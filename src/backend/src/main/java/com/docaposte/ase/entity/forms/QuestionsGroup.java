// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity.forms;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "questions_group")

@Builder
@AllArgsConstructor
@NoArgsConstructor

@Getter
@Setter
public class QuestionsGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "questions_group_group_id_seq")
    @SequenceGenerator(name = "questions_group_group_id_seq", sequenceName = "questions_group_group_id_seq", allocationSize = 1)
    @Column(name = "group_id")
    private Long groupId;

}
