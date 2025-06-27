// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.Instant;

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
public class TrackingRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tracking_request_seq_gen")
    @SequenceGenerator(name = "tracking_request_seq_gen", sequenceName = "tracking_request_id_seq", allocationSize = 100)
    @Column(name = "id")
    private Long id;

    private Instant creationDate;
    private Long durationMs;
    private String uri;
    private Long userId;
    private Integer responseCode;
    private String uiVersion;
    private Instant userTime;
    private Instant accessTokenExpirationDate;
    private Instant refreshTokenExpirationDate;
    private Instant nextcloudTokenExpirationDate;
}
