// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import com.docaposte.ase.dto.DocumentGroupDto;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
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
public class DocumentCategory {

    @Id
    private Long id;

    private String documentName;
    private String categoryCode;
    private String categoryLabel;
    private Boolean visible;
    private Boolean sendToVault;
    private String permissionCode;


    public DocumentGroupDto toDocumentGroup() {
        return DocumentGroupDto.builder()
                .category(categoryLabel)
                .permissionCode(permissionCode)
                .build();
    }
}
