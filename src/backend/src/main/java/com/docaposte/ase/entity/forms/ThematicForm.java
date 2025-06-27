// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity.forms;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "thematic_form")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ThematicForm {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tf_id_sec")
    @SequenceGenerator(name = "tf_id_sec", sequenceName = "thematic_form_thematic_form_id_seq", allocationSize = 1)
    @Column(name = "thematic_form_id")
    private Long thematicFormId;

    @ManyToOne
    @JoinColumn(name = "form_id", nullable = false)
    private Form form;

    @ManyToOne
    @JoinColumn(name = "thematic_sheet_id", nullable = false)
    private ThematicSheet thematicSheet;

}
