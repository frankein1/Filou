// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.time.Instant;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class UploadFileDto {

    private MultipartFile file;

    @NotEmpty
    private String path;
    private Instant souvenirOriginalDate;
    private String souvenirDescription;
    private String souvenirPlace;
    private String souvenirName;

}
