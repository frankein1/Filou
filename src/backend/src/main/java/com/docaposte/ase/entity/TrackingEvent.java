// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.Instant;

import org.hibernate.annotations.Type;

import com.docaposte.ase.dto.TrackingEventData;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
public class TrackingEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tracking_event_seq_gen")
    @SequenceGenerator(name = "tracking_event_seq_gen", sequenceName = "tracking_event_id_seq", allocationSize = 100)
    @Column(name = "id")
    private Long id;

    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    private String code;

    private Long idUser;

    private Long idChild;

    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private TrackingEventData data;
}
