// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import org.hibernate.annotations.Type;

import com.docaposte.ase.dto.PortraitDataDto;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table
public class Portrait {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "portrait_seq_gen")
    @SequenceGenerator(name = "portrait_seq_gen", sequenceName = "portrait_id_portrait_seq", allocationSize = 1)
    @Column(name = "id_portrait")
    private Long portraitId;

    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private PortraitDataDto portraitData;

    @OneToOne
    @JoinColumn(name = "id_child")
    private Child child;
}
