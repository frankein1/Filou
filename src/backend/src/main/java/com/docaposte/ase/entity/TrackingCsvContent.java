// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.sql.Types;
import java.time.Instant;
import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;

import com.docaposte.ase.csv.dto.ReportCsvDto;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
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
public class TrackingCsvContent {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tracking_csv_content_seq_gen")
    @SequenceGenerator(name = "tracking_csv_content_seq_gen", sequenceName = "tracking_csv_content_id_seq", allocationSize = 1)

    @Column(name = "id")
    private Long id;

    private String fileName;

    @Lob
    @JdbcTypeCode(Types.BINARY)
    @Column(columnDefinition = "BYTEA")
    private byte[] content;

    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private List<ReportCsvDto> report;

    @ManyToOne
    @JoinColumn(name = "id_department")
    private Department department;

    private Instant createdDate;

    private Long fileSize;

    private Long processingTimeMs;
}
