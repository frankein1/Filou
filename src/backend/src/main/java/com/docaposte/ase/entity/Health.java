// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import org.hibernate.annotations.Type;

import com.docaposte.ase.dto.HealthDataDto;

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
public class Health {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "health_seq_gen")
    @SequenceGenerator(name = "health_seq_gen", sequenceName = "health_id_health_seq", allocationSize = 1)
    @Column(name = "id_health")
    private Long healthId;

    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private HealthDataDto healthData;

    @OneToOne
    @JoinColumn(name = "id_child")
    private Child child;

}
