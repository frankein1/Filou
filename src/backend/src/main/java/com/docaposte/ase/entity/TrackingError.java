// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.Instant;

import com.docaposte.ase.enums.EnumTrackingErrorType;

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
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table
public class TrackingError {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tracking_error_seq_gen")
    @SequenceGenerator(name = "tracking_error_seq_gen", sequenceName = "tracking_error_id_seq", allocationSize = 100)
    @Column(name = "id")
    private Long id;

    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Enumerated(EnumType.STRING)
    private EnumTrackingErrorType type;

    private String code;

    private String error;

    private Long idUser;

    private Long idChild;
}
