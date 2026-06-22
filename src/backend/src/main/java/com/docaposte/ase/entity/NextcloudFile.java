// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.docaposte.ase.dto.FileMetadata;
import com.docaposte.ase.dto.NextcloudFileDto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
public class NextcloudFile {

    @Id
    private String fileId;

    @JdbcTypeCode(SqlTypes.JSON)
    private FileMetadata metadata;

    @Column(name = "created_date")
    private Instant createdDate;

    @JoinColumn(name = "child_id")
    @ManyToOne
    private Child child;

    @Column(name = "vault_processed")
    private boolean vaultProcessed;

    public NextcloudFileDto dto(){
        return NextcloudFileDto.builder()
                .createdDate(createdDate)
                .fileId(fileId)
                .metadata(metadata)
                .vaultProcessed(vaultProcessed)
                .build();
    }
}
