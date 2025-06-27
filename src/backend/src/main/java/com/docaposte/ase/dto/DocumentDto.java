// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.ObjectUtils;

import com.docaposte.ase.enums.FilePermission;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class DocumentDto {

    @EqualsAndHashCode.Include
    @ToString.Include
    String path;

    @EqualsAndHashCode.Include
    @ToString.Include
    String name;

    String category;
    @JsonProperty("is_directory")
    boolean directory;

    List<FilePermission> permissions;

    boolean expected;

    Set<DocumentDto> documents;

    String contentType;
    String categoryCode;
    String fileId;

    String folder;
    String folderPath;

    Instant modificationDate;
    int nbDocuments;

    Instant uploadDate;
    Instant souvenirDate;
    String souvenirDescription;
    String souvenirPlace;
    String souvenirName;
    String souvenirAuthorFirstName;
    String souvenirAuthorLastName;

    public Instant getFirstNotNullDate() {
        return ObjectUtils.firstNonNull(souvenirDate, modificationDate, uploadDate);
    }
}
