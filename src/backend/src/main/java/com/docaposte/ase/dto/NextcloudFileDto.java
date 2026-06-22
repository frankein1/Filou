// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.time.Instant;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NextcloudFileDto {

    private String fileId;
    private FileMetadata metadata;
    private Instant createdDate;
    private boolean vaultProcessed;
}
