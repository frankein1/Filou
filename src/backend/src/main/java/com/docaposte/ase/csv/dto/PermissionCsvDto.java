// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.csv.dto;

import com.docaposte.ase.csv.CsvBooleanValidator;
import com.docaposte.ase.csv.CsvIntegerValidator;
import com.docaposte.ase.csv.CsvLocalDateValidator;
import com.docaposte.ase.csv.CsvLongValidator;
import com.docaposte.ase.util.CsvUtils;
import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvDate;
import com.opencsv.bean.validators.PreAssignmentValidator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PermissionCsvDto {

    @Size(max = 100)
    @CsvBindByName(column = "code_permission")
    @NotBlank(message = "code_permission must not be null or empty")
    private String permissionCode;

    @CsvBindByName(column = "id_profil")
    @PreAssignmentValidator(validator = CsvLongValidator.class)
    @NotNull
    private Long idProfile;

}
