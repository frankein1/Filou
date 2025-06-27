// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import com.docaposte.ase.entity.forms.FormLink;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "form_link_activity")

@Builder
@AllArgsConstructor
@NoArgsConstructor

@Getter
@Setter
public class FormLinkActivity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "form_link_activity_id_seq")
    @SequenceGenerator(name = "form_link_activity_id_seq", sequenceName = "form_link_activity_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @OneToOne
    @JoinColumn(name = "form_link_id")
    private FormLink formLink;

    @Column(name = "click_date")
    private Instant clickDate;

    @Column(name = "child_id")
    private Long childId;
}
