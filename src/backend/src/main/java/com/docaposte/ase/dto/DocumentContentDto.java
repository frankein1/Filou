// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.io.InputStream;
import java.util.List;

import lombok.Data;

@Data
public class DocumentContentDto {

    private String documentName;
    private InputStream singleFileContent;
    private DocumentDto singleDocumentToStream;
    private String contentType;
    private List<DocumentDto> documentsToStream;
}
